package ru.project.usersorter.web;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.TestSource;
import org.junit.platform.engine.discovery.ClassNameFilter;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Dev-реализация {@link TestDashboard} поверх JUnit Platform Launcher.
 *
 * <p>Класс находится в тестовых исходниках: в обычную сборку приложения
 * и в {@code WebMain} JUnit не попадает. Прогон выполняется в отдельном
 * daemon-потоке, поэтому HTTP-запросы не блокируются; состояние обновляется
 * по мере выполнения тестов.</p>
 */
public final class JUnitTestDashboard implements TestDashboard {

    /**
     * Пакет, тесты которого запускаются по умолчанию.
     */
    public static final String DEFAULT_PACKAGE = "ru.project.usersorter";
    private static final String DEFAULT_CLASS_NAME_PATTERN = ".*Test";
    private static final int MAX_MESSAGE_LENGTH = 6000;
    private static final int MAX_STACK_FRAMES = 24;

    private final LauncherDiscoveryRequest request;
    private final Object lock = new Object();
    private final Map<String, MutableClass> classes = new TreeMap<>();
    private final Map<String, Long> startedNanos = new LinkedHashMap<>();

    private State state = State.NEVER_RUN;
    private long startedAtEpochMs;
    private long finishedAtEpochMs;
    private String error = "";
    private volatile Snapshot snapshot =
            new Snapshot(State.NEVER_RUN, 0L, 0L, 0, 0, 0, 0, "", List.of());

    /**
     * Создаёт панель, запускающую все тесты пакета {@code ru.project.usersorter}.
     */
    public JUnitTestDashboard() {
        this(defaultRequest());
    }

    JUnitTestDashboard(LauncherDiscoveryRequest request) {
        this.request = Objects.requireNonNull(request, "request");
    }

    private static LauncherDiscoveryRequest defaultRequest() {
        return LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectPackage(DEFAULT_PACKAGE))
                .filters(ClassNameFilter.includeClassNamePatterns(DEFAULT_CLASS_NAME_PATTERN))
                .build();
    }

    @Override
    public Snapshot snapshot() {
        return snapshot;
    }

    @Override
    public void startRun() {
        synchronized (lock) {
            if (state == State.RUNNING) {
                return;
            }
            state = State.RUNNING;
            startedAtEpochMs = System.currentTimeMillis();
            finishedAtEpochMs = 0L;
            error = "";
            classes.clear();
            startedNanos.clear();
            publishLocked();
        }
        Thread worker = new Thread(this::runTests, "usersorter-tests");
        worker.setDaemon(true);
        worker.start();
    }

    private void runTests() {
        String runError = "";
        try {
            Launcher launcher = LauncherFactory.create();
            TestPlan plan = launcher.discover(request);
            synchronized (lock) {
                applyDiscoveryLocked(plan);
                publishLocked();
            }
            launcher.execute(plan, new Listener(plan));
        } catch (Throwable throwable) {
            runError = formatThrowable(throwable);
        } finally {
            synchronized (lock) {
                if (!runError.isEmpty()) {
                    error = runError;
                }
                state = State.FINISHED;
                finishedAtEpochMs = System.currentTimeMillis();
                publishLocked();
            }
        }
    }

    private void applyDiscoveryLocked(TestPlan plan) {
        classes.clear();
        startedNanos.clear();
        for (TestIdentifier root : plan.getRoots()) {
            collectTestsLocked(plan, root);
        }
    }

    private void collectTestsLocked(TestPlan plan, TestIdentifier identifier) {
        if (identifier.isTest()) {
            ensureTestLocked(plan, identifier);
            return;
        }
        for (TestIdentifier child : plan.getChildren(identifier)) {
            collectTestsLocked(plan, child);
        }
    }

    private MutableTest ensureTestLocked(TestPlan plan, TestIdentifier identifier) {
        String className = resolveClassName(plan, identifier);
        MutableClass owner = classes.get(className);
        if (owner == null) {
            owner = new MutableClass(className, resolveClassDisplayName(plan, identifier, className));
            classes.put(className, owner);
        }
        for (MutableTest test : owner.tests) {
            if (test.id.equals(identifier.getUniqueId())) {
                return test;
            }
        }
        MutableTest test = new MutableTest(identifier.getUniqueId(),
                identifier.getLegacyReportingName(), identifier.getDisplayName());
        owner.tests.add(test);
        return test;
    }

    private static String resolveClassName(TestPlan plan, TestIdentifier identifier) {
        TestIdentifier current = identifier;
        while (current != null) {
            TestSource source = current.getSource().orElse(null);
            if (source instanceof MethodSource methodSource) {
                return methodSource.getClassName();
            }
            if (source instanceof ClassSource classSource) {
                return classSource.getClassName();
            }
            current = plan.getParent(current).orElse(null);
        }
        return "Тесты";
    }

    private static String resolveClassDisplayName(TestPlan plan, TestIdentifier identifier, String className) {
        TestIdentifier current = identifier;
        while (current != null) {
            TestSource source = current.getSource().orElse(null);
            if (source instanceof ClassSource) {
                String displayName = current.getDisplayName();
                if (displayName != null && !displayName.isBlank()) {
                    return displayName;
                }
            }
            current = plan.getParent(current).orElse(null);
        }
        int nested = className.lastIndexOf('$');
        if (nested >= 0 && nested + 1 < className.length()) {
            return className.substring(nested + 1);
        }
        int dot = className.lastIndexOf('.');
        return dot >= 0 && dot + 1 < className.length() ? className.substring(dot + 1) : className;
    }

    private boolean markPendingFailedLocked(String className, String message) {
        return markPendingLocked(className, Status.FAILED, message);
    }

    private boolean markPendingSkippedLocked(String className, String reason) {
        return markPendingLocked(className, Status.SKIPPED, reason);
    }

    private boolean markPendingLocked(String className, Status status, String message) {
        MutableClass owner = classes.get(className);
        if (owner == null) {
            return false;
        }
        boolean changed = false;
        for (MutableTest test : owner.tests) {
            if (test.status == Status.PENDING || test.status == Status.RUNNING) {
                test.status = status;
                test.message = message == null ? "" : message;
                changed = true;
            }
        }
        return changed;
    }

    private void publishLocked() {
        int total = 0;
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        List<TestClass> classSnapshots = new ArrayList<>(classes.size());
        for (MutableClass owner : classes.values()) {
            List<TestCase> tests = new ArrayList<>(owner.tests.size());
            for (MutableTest test : owner.tests) {
                total++;
                switch (test.status) {
                    case PASSED -> passed++;
                    case FAILED -> failed++;
                    case SKIPPED -> skipped++;
                    default -> {
                        // PENDING и RUNNING в счётчики завершённых не входят
                    }
                }
                tests.add(new TestCase(test.id, test.name, test.displayName,
                        test.status, test.durationMs, test.message));
            }
            classSnapshots.add(new TestClass(owner.className, owner.displayName, tests));
        }
        snapshot = new Snapshot(state, startedAtEpochMs, finishedAtEpochMs,
                total, passed, failed, skipped, error, classSnapshots);
    }

    static String formatThrowable(Throwable throwable) {
        StringBuilder out = new StringBuilder();
        appendThrowable(out, throwable);
        String text = out.toString();
        if (text.length() > MAX_MESSAGE_LENGTH) {
            return text.substring(0, MAX_MESSAGE_LENGTH) + "\n…";
        }
        return text;
    }

    private static void appendThrowable(StringBuilder out, Throwable throwable) {
        out.append(throwable.getClass().getName());
        String message = throwable.getMessage();
        if (message != null && !message.isBlank()) {
            out.append(": ").append(message);
        }
        StackTraceElement[] frames = throwable.getStackTrace();
        int shown = Math.min(frames.length, MAX_STACK_FRAMES);
        for (int i = 0; i < shown; i++) {
            out.append("\n    at ").append(frames[i]);
        }
        if (frames.length > shown) {
            out.append("\n    ... ещё ").append(frames.length - shown).append(" строк стека");
        }
        Throwable cause = throwable.getCause();
        int depth = 0;
        while (cause != null && cause != throwable && depth < 4) {
            out.append("\nCaused by: ");
            appendThrowable(out, cause);
            cause = cause.getCause();
            depth++;
        }
    }

    private final class Listener implements TestExecutionListener {

        private final TestPlan plan;

        private Listener(TestPlan plan) {
            this.plan = plan;
        }

        @Override
        public void executionStarted(TestIdentifier identifier) {
            if (!identifier.isTest()) {
                return;
            }
            synchronized (lock) {
                MutableTest test = ensureTestLocked(plan, identifier);
                test.status = Status.RUNNING;
                test.message = "";
                startedNanos.put(identifier.getUniqueId(), System.nanoTime());
                publishLocked();
            }
        }

        @Override
        public void executionFinished(TestIdentifier identifier, TestExecutionResult result) {
            synchronized (lock) {
                if (identifier.isTest()) {
                    MutableTest test = ensureTestLocked(plan, identifier);
                    Long started = startedNanos.remove(identifier.getUniqueId());
                    test.durationMs = started == null
                            ? 0L
                            : Math.max(0L, (System.nanoTime() - started) / 1_000_000L);
                    switch (result.getStatus()) {
                        case SUCCESSFUL -> {
                            test.status = Status.PASSED;
                            test.message = "";
                        }
                        case ABORTED -> {
                            test.status = Status.SKIPPED;
                            test.message = result.getThrowable()
                                    .map(JUnitTestDashboard::formatThrowable).orElse("");
                        }
                        case FAILED -> {
                            test.status = Status.FAILED;
                            test.message = result.getThrowable()
                                    .map(JUnitTestDashboard::formatThrowable)
                                    .orElse("Тест завершился с ошибкой без описания.");
                        }
                    }
                    publishLocked();
                } else if (result.getStatus() == TestExecutionResult.Status.FAILED) {
                    String className = resolveClassName(plan, identifier);
                    String message = result.getThrowable()
                            .map(JUnitTestDashboard::formatThrowable)
                            .orElse("Ошибка контейнера тестов.");
                    if (markPendingFailedLocked(className, message)) {
                        publishLocked();
                    }
                }
            }
        }

        @Override
        public void executionSkipped(TestIdentifier identifier, String reason) {
            synchronized (lock) {
                String text = reason == null ? "" : reason;
                if (identifier.isTest()) {
                    MutableTest test = ensureTestLocked(plan, identifier);
                    test.status = Status.SKIPPED;
                    test.message = text;
                    publishLocked();
                } else {
                    String className = resolveClassName(plan, identifier);
                    if (markPendingSkippedLocked(className, text)) {
                        publishLocked();
                    }
                }
            }
        }
    }

    private static final class MutableClass {
        private final String className;
        private final String displayName;
        private final List<MutableTest> tests = new ArrayList<>();

        private MutableClass(String className, String displayName) {
            this.className = className;
            this.displayName = displayName;
        }
    }

    private static final class MutableTest {
        private final String id;
        private final String name;
        private final String displayName;
        private Status status = Status.PENDING;
        private long durationMs;
        private String message = "";

        private MutableTest(String id, String name, String displayName) {
            this.id = id;
            this.name = name;
            this.displayName = displayName;
        }
    }
}
