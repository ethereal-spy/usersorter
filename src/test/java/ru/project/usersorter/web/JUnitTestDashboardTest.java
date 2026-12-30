package ru.project.usersorter.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@Timeout(20)
class JUnitTestDashboardTest {

    @Test
    void shouldRunPassingFixtureAndCollectResults() throws Exception {
        JUnitTestDashboard dashboard = new JUnitTestDashboard(requestFor(DashboardPassingFixture.class));
        TestDashboard.Snapshot initial = dashboard.snapshot();
        assertEquals(TestDashboard.State.NEVER_RUN, initial.state());
        assertEquals(0, initial.total());
        assertTrue(initial.classes().isEmpty());

        dashboard.startRun();
        TestDashboard.Snapshot done = awaitFinished(dashboard);

        assertEquals(TestDashboard.State.FINISHED, done.state());
        assertEquals("", done.error());
        assertEquals(4, done.total());
        assertEquals(4, done.passed());
        assertEquals(0, done.failed());
        assertEquals(0, done.skipped());
        assertEquals(1, done.classes().size());

        TestDashboard.TestClass testClass = done.classes().get(0);
        assertEquals(DashboardPassingFixture.class.getName(), testClass.className());
        assertEquals("DashboardPassingFixture", testClass.displayName());
        assertEquals(4, testClass.tests().size());
        assertTrue(testClass.tests().stream()
                .allMatch(test -> test.status() == TestDashboard.Status.PASSED));
        assertTrue(testClass.tests().stream()
                .allMatch(test -> test.durationMs() >= 0L));
        assertTrue(testClass.tests().stream()
                .anyMatch(test -> "значение 1".equals(test.displayName())));
        assertTrue(testClass.tests().stream()
                .anyMatch(test -> "значение 2".equals(test.displayName())));
        assertTrue(done.finishedAtEpochMs() >= done.startedAtEpochMs());
    }

    @Test
    void shouldReportFailedAndSkippedTestsWithMessages() throws Exception {
        JUnitTestDashboard dashboard = new JUnitTestDashboard(requestFor(DashboardMixedFixture.class));
        dashboard.startRun();
        TestDashboard.Snapshot done = awaitFinished(dashboard);

        assertEquals(TestDashboard.State.FINISHED, done.state());
        assertEquals("", done.error());
        assertEquals(3, done.total());
        assertEquals(1, done.passed());
        assertEquals(1, done.failed());
        assertEquals(1, done.skipped());

        List<TestDashboard.TestCase> tests = done.classes().get(0).tests();
        TestDashboard.TestCase passed = find(tests, TestDashboard.Status.PASSED);
        assertEquals("", passed.message());
        TestDashboard.TestCase failed = find(tests, TestDashboard.Status.FAILED);
        assertTrue(failed.message().contains("два плюс два"));
        assertTrue(failed.message().contains("AssertionFailedError"));
        TestDashboard.TestCase skipped = find(tests, TestDashboard.Status.SKIPPED);
        assertEquals("пока отключён", skipped.message());
    }

    @Test
    void shouldResetResultsOnNextRun() throws Exception {
        JUnitTestDashboard dashboard = new JUnitTestDashboard(requestFor(DashboardMixedFixture.class));
        dashboard.startRun();
        TestDashboard.Snapshot first = awaitFinished(dashboard);

        dashboard.startRun();
        TestDashboard.Snapshot second = awaitFinished(dashboard);

        assertEquals(TestDashboard.State.FINISHED, second.state());
        assertEquals(first.total(), second.total());
        assertEquals(1, second.passed());
        assertEquals(1, second.failed());
        assertEquals(1, second.skipped());
        assertTrue(second.startedAtEpochMs() >= first.startedAtEpochMs());
        assertTrue(second.finishedAtEpochMs() >= first.finishedAtEpochMs());
        assertFalse(second.classes().isEmpty());
    }

    @Test
    void shouldFormatThrowableWithCause() {
        RuntimeException error = new IllegalStateException("верхняя",
                new IllegalArgumentException("нижняя"));

        String text = JUnitTestDashboard.formatThrowable(error);

        assertTrue(text.contains("java.lang.IllegalStateException: верхняя"));
        assertTrue(text.contains("Caused by: java.lang.IllegalArgumentException: нижняя"));
    }

    @Test
    void shouldSerializeDashboardSnapshotToJson() {
        TestDashboard.Snapshot snapshot = new TestDashboard.Snapshot(
                TestDashboard.State.FINISHED, 1000L, 2500L, 2, 1, 1, 0,
                "ошибка \"запуска\"\nстрока",
                List.of(new TestDashboard.TestClass("ru.example.SampleTest", "SampleTest", List.of(
                        new TestDashboard.TestCase("id-1", "shouldPass", "shouldPass()",
                                TestDashboard.Status.PASSED, 12L, ""),
                        new TestDashboard.TestCase("id-2", "shouldFail", "shouldFail()",
                                TestDashboard.Status.FAILED, 30L, "Ошибка: \"значение\"\n<tag>")))));

        String json = TestDashboardJson.toJson(snapshot);

        assertTrue(json.startsWith("{\"state\":\"FINISHED\""));
        assertTrue(json.contains("\"startedAt\":1000"));
        assertTrue(json.contains("\"finishedAt\":2500"));
        assertTrue(json.contains("\"total\":2,\"passed\":1,\"failed\":1,\"skipped\":0"));
        assertTrue(json.contains("\"error\":\"ошибка \\\"запуска\\\"\\nстрока\""));
        assertTrue(json.contains("\"className\":\"ru.example.SampleTest\""));
        assertTrue(json.contains("\"status\":\"PASSED\""));
        assertTrue(json.contains("\"message\":\"Ошибка: \\\"значение\\\"\\n<tag>\""));
        assertFalse(json.contains("\\n<tag>") == false);
    }

    @Test
    void shouldQuoteSpecialCharactersForJson() {
        assertEquals("null", TestDashboardJson.quote(null));
        assertEquals("\"\"", TestDashboardJson.quote(""));
        assertEquals("\"a\\\\b\\\"c\\n\"", TestDashboardJson.quote("a\\b\"c\n"));
        assertEquals("\"\\u0001\\t\\r\\b\\f\"", TestDashboardJson.quote("\u0001\t\r\b\f"));
    }

    private static TestDashboard.TestCase find(List<TestDashboard.TestCase> tests, TestDashboard.Status status) {
        return tests.stream()
                .filter(test -> test.status() == status)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Нет теста со статусом " + status));
    }

    private static LauncherDiscoveryRequest requestFor(Class<?>... classes) {
        return LauncherDiscoveryRequestBuilder.request()
                .selectors(Arrays.stream(classes).map(DiscoverySelectors::selectClass).toList())
                .build();
    }

    private static TestDashboard.Snapshot awaitFinished(JUnitTestDashboard dashboard) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(15);
        while (System.nanoTime() < deadline) {
            TestDashboard.Snapshot snapshot = dashboard.snapshot();
            if (snapshot.state() == TestDashboard.State.FINISHED) {
                return snapshot;
            }
            Thread.sleep(20L);
        }
        fail("Тесты не завершились за отведённое время: " + dashboard.snapshot().state());
        return dashboard.snapshot();
    }
}
