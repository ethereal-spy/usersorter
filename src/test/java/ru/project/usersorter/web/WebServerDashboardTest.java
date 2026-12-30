package ru.project.usersorter.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(15)
class WebServerDashboardTest {

    @TempDir
    Path dataDir;

    private WebServer server;
    private HttpClient client;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void shouldNotExposeTestsTabAndRoutesInNormalMode() throws Exception {
        start(new WebServer(0, dataDir));

        HttpResponse<String> page = get("/");
        assertEquals(200, page.statusCode());
        String html = page.body();
        assertFalse(html.contains("class=\"page-tabs\""));
        assertFalse(html.contains("id=\"view-tests\""));
        assertFalse(html.contains("id=\"tests-list\""));
        assertFalse(html.contains("id=\"tests-run-button\""));
        assertFalse(html.contains("class=\"card tests-card\""));

        HttpResponse<String> status = get("/tests/status");
        assertEquals(404, status.statusCode());
        HttpResponse<String> run = post("/tests/run");
        assertEquals(404, run.statusCode());

        assertTrue(server.bindAddress().isAnyLocalAddress());
    }

    @Test
    void shouldRenderTestsTabAndStatusInDevMode() throws Exception {
        StubDashboard dashboard = new StubDashboard();
        start(new WebServer(0, dataDir, dashboard));

        HttpResponse<String> appPage = get("/");
        assertEquals(200, appPage.statusCode());
        String appHtml = appPage.body();
        assertTrue(appHtml.contains("id=\"view-app\" checked"));
        assertTrue(appHtml.contains("id=\"view-tests\">"));
        assertTrue(appHtml.contains(">Приложение</label>"));
        assertTrue(appHtml.contains(">Тесты</label>"));
        assertTrue(appHtml.contains("id=\"tests-run-form\""));
        assertTrue(appHtml.contains("action=\"/tests/run\""));
        assertTrue(appHtml.contains("Запустить все тесты"));
        assertTrue(appHtml.contains("Тесты ещё не запускались"));
        assertTrue(appHtml.contains("page-panel page-panel-app"));
        assertTrue(appHtml.contains("page-panel page-panel-tests"));

        HttpResponse<String> testsPage = get("/?tab=tests");
        assertEquals(200, testsPage.statusCode());
        assertTrue(testsPage.body().contains("id=\"view-tests\" checked"));
        assertFalse(testsPage.body().contains("id=\"view-app\" checked"));

        HttpResponse<String> status = get("/tests/status");
        assertEquals(200, status.statusCode());
        assertTrue(status.headers().firstValue("Content-Type").orElse("")
                .startsWith("application/json"));
        assertEquals("no-store", status.headers().firstValue("Cache-Control").orElse(""));
        assertEquals("nosniff", status.headers().firstValue("X-Content-Type-Options").orElse(""));
        assertTrue(status.body().startsWith("{\"state\":\"NEVER_RUN\""));
        assertTrue(status.body().contains("\"classes\":[]"));

        assertTrue(server.bindAddress().isLoopbackAddress());
    }

    @Test
    void shouldStartRunViaPostAndRedirectToTestsTab() throws Exception {
        StubDashboard dashboard = new StubDashboard();
        start(new WebServer(0, dataDir, dashboard));

        HttpResponse<String> run = post("/tests/run");
        assertEquals(303, run.statusCode());
        assertEquals("/?tab=tests", run.headers().firstValue("Location").orElse(""));
        assertEquals(1, dashboard.starts.get());

        HttpResponse<String> runAgain = post("/tests/run");
        assertEquals(303, runAgain.statusCode());
        assertEquals(2, dashboard.starts.get());

        HttpResponse<String> statusPost = post("/tests/status");
        assertEquals(405, statusPost.statusCode());
        assertEquals("GET", statusPost.headers().firstValue("Allow").orElse(""));

        HttpResponse<String> runGet = get("/tests/run");
        assertEquals(405, runGet.statusCode());
        assertEquals("POST", runGet.headers().firstValue("Allow").orElse(""));
    }

    @Test
    void shouldRenderRunningSnapshotAndJsonDetails() throws Exception {
        StubDashboard dashboard = new StubDashboard();
        dashboard.current = new TestDashboard.Snapshot(
                TestDashboard.State.RUNNING, 1000L, 0L, 2, 1, 0, 0, "",
                List.of(new TestDashboard.TestClass("ru.example.SampleTest", "SampleTest", List.of(
                        new TestDashboard.TestCase("id-1", "shouldPass", "shouldPass()",
                                TestDashboard.Status.PASSED, 12L, ""),
                        new TestDashboard.TestCase("id-2", "shouldWork", "shouldWork()",
                                TestDashboard.Status.RUNNING, 0L, "")))));
        start(new WebServer(0, dataDir, dashboard));

        assertTrue(get("/?tab=tests").body().contains("Тесты выполняются…"));

        HttpResponse<String> status = get("/tests/status");
        assertEquals(200, status.statusCode());
        String json = status.body();
        assertTrue(json.contains("\"state\":\"RUNNING\""));
        assertTrue(json.contains("\"startedAt\":1000"));
        assertTrue(json.contains("\"total\":2,\"passed\":1,\"failed\":0,\"skipped\":0"));
        assertTrue(json.contains("\"className\":\"ru.example.SampleTest\""));
        assertTrue(json.contains("\"displayName\":\"shouldPass()\""));
        assertTrue(json.contains("\"status\":\"PASSED\",\"durationMs\":12"));
        assertTrue(json.contains("\"status\":\"RUNNING\",\"durationMs\":0"));
    }

    @Test
    void shouldRunJUnitFixtureThroughHttpAndExposeResults() throws Exception {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectClass(DashboardMixedFixture.class))
                .build();
        JUnitTestDashboard dashboard = new JUnitTestDashboard(request);
        start(new WebServer(0, dataDir, dashboard));

        HttpResponse<String> run = post("/tests/run");
        assertEquals(303, run.statusCode());

        String json = awaitFinishedJson();
        assertTrue(json.contains("\"state\":\"FINISHED\""));
        assertTrue(json.contains("\"total\":3,\"passed\":1,\"failed\":1,\"skipped\":1"));
        assertTrue(json.contains("\"className\":\"" + DashboardMixedFixture.class.getName() + "\""));
        assertTrue(json.contains("два плюс два"));
        assertTrue(json.contains("пока отключён"));
        assertFalse(json.contains("\"status\":\"PENDING\""));
        assertFalse(json.contains("\"status\":\"RUNNING\""));
    }

    private String awaitFinishedJson() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        String json = "";
        while (System.nanoTime() < deadline) {
            json = get("/tests/status").body();
            if (json.contains("\"state\":\"FINISHED\"")) {
                return json;
            }
            Thread.sleep(25L);
        }
        return json;
    }

    private void start(WebServer webServer) throws IOException {
        server = webServer;
        server.start();
        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    private URI base() {
        return URI.create("http://127.0.0.1:" + server.port());
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(base().resolve(path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> post(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(base().resolve(path))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static final class StubDashboard implements TestDashboard {

        private final AtomicInteger starts = new AtomicInteger();
        private volatile Snapshot current = new Snapshot(
                State.NEVER_RUN, 0L, 0L, 0, 0, 0, 0, "", List.of());

        @Override
        public Snapshot snapshot() {
            return current;
        }

        @Override
        public void startRun() {
            starts.incrementAndGet();
        }
    }
}
