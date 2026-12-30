package ru.project.usersorter.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(10)
class WebServerTest {

    private static final Pattern ID_PATTERN = Pattern.compile("id-pill id-pill-(?:even|odd)\">(\\d+)<");
    private static final Pattern NAME_PATTERN = Pattern.compile("</span></td>\\s*<td>([^<]+)</td>");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("class=\"email-cell\">([^<]+)</td>");

    @TempDir
    Path dataDir;

    private WebServer server;
    private HttpClient client;
    private URI base;

    @BeforeEach
    void startServer() throws IOException {
        server = new WebServer(0, dataDir);
        server.start();
        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        base = URI.create("http://localhost:" + server.port());
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void shouldRenderEmptyPageWithThemeToggle() throws Exception {
        HttpResponse<String> response = get("/");

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("text/html"));
        assertEquals("no-store", response.headers().firstValue("Cache-Control").orElse(""));
        assertEquals("nosniff", response.headers().firstValue("X-Content-Type-Options").orElse(""));
        String body = response.body();
        assertTrue(body.contains("<title>User Sorter — веб-интерфейс</title>"));
        assertTrue(body.contains("id=\"theme-toggle\""));
        assertTrue(body.contains("aria-label=\"Переключить тему\""));
        assertTrue(body.contains("aria-pressed=\"false\""));
        assertTrue(body.contains("usersorter-theme"));
        assertTrue(body.contains("prefers-color-scheme"));
        assertTrue(body.contains("Коллекция: <strong>0</strong>"));
        assertTrue(body.contains("0 записей"));
        assertTrue(body.contains("Пока нет пользователей"));
        assertTrue(body.contains("Пока нет расчётов"));
        assertTrue(body.contains("<div class=\"result-number\">—</div>"));
        assertTrue(body.contains("Файлы не найдены в data/"));
        assertTrue(body.contains("id=\"tab-manual\" checked"));
        assertFalse(body.contains("id=\"tab-random\" checked"));
        assertFalse(body.contains("id=\"tab-file\" checked"));
        assertTrue(body.contains("id=\"manual-form\""));
        assertTrue(body.contains("id=\"manual-count\""));
        assertTrue(body.contains("name=\"size\" id=\"manual-count\" min=\"1\" max=\"100\" value=\"1\""));
        assertTrue(body.contains("id=\"manual-rows\""));
        assertTrue(body.contains("id=\"manual-row-template\""));
        assertTrue(body.contains("<legend>Пользователь 1</legend>"));
        assertTrue(body.contains("class=\"status-pill status-pending\""));
        assertTrue(body.contains("id=\"sort-form\""));
        assertTrue(body.contains("form=\"sort-form\""));
        assertTrue(body.contains("name=\"field\""));
        assertTrue(body.contains("name=\"algorithm\""));
        assertTrue(body.contains("name=\"mode\""));
        assertTrue(body.contains("<option value=\"BUBBLE\" selected>Пузырьковая</option>"));
    }

    @Test
    void shouldLoadManualUserViaRedirectAndShowFlashOnce() throws Exception {
        assertRedirect(postManual("1", "2", " Анна ", " anna@example.org "));

        HttpResponse<String> failedBeforeGet = postManual("1", "0", "Виктор", "viktor@example.org");
        assertEquals(400, failedBeforeGet.statusCode());
        assertTrue(failedBeforeGet.body().contains("Пользователь 1: недопустимый id"));
        assertFalse(failedBeforeGet.body().contains("Коллекция загружена."));

        String page = get("/").body();
        assertTrue(page.contains("Анна"));
        assertTrue(page.contains("anna@example.org"));
        assertTrue(page.contains("id-pill id-pill-even\">2</span>"));
        assertTrue(page.contains("Коллекция загружена."));
        assertTrue(page.contains("Пользователь: User{id=2, name=&#39;Анна&#39;, email=&#39;anna@example.org&#39;}"));
        assertTrue(page.contains("Коллекция: <strong>1</strong>&nbsp;пользователь"));
        assertTrue(page.contains("1 запись"));
        assertTrue(page.contains("id=\"tab-manual\" checked"));
        assertFalse(get("/").body().contains("Коллекция загружена."));

        assertRedirect(postManual("1", "3", "Виктор", "viktor@example.org"));
        String replaced = get("/").body();
        assertTrue(replaced.contains("Виктор"));
        assertFalse(replaced.contains("Анна"));
        assertTrue(replaced.contains("id-pill id-pill-odd\">3</span>"));
    }

    @Test
    void shouldLoadSeveralManualUsersAtOnce() throws Exception {
        assertRedirect(postManual("2",
                "4", "Яна", "yana@example.org",
                "3", "Борис", "boris@example.org"));

        String page = get("/").body();
        assertEquals(List.of("4", "3"), matches(ID_PATTERN, page));
        assertEquals(List.of("Яна", "Борис"), matches(NAME_PATTERN, page));
        assertTrue(page.contains("Коллекция загружена."));
        assertTrue(page.contains("Вручную: 2 пользователя"));
        assertTrue(page.contains("Коллекция: <strong>2</strong>&nbsp;пользователя"));
        assertTrue(page.contains("id=\"tab-manual\" checked"));

        HttpResponse<String> fewerRows = postManual("2", "5", "Глеб", "gleb@example.org");
        assertEquals(400, fewerRows.statusCode());
        assertTrue(fewerRows.body().contains("Количество строк с пользователями не совпадает"));
        assertTrue(get("/").body().contains("Яна"));

        HttpResponse<String> invalidSecond = postManual("2",
                "5", "Глеб", "gleb@example.org",
                "6", "А", "gleb@example.org");
        assertEquals(400, invalidSecond.statusCode());
        assertTrue(invalidSecond.body().contains("Пользователь 2: недопустимая длина имени"));
        assertTrue(invalidSecond.body().contains("name=\"size\" id=\"manual-count\" min=\"1\" max=\"100\" value=\"2\""));
        assertTrue(invalidSecond.body().contains("value=\"5\""));
        assertTrue(invalidSecond.body().contains("value=\"Глеб\""));
        assertTrue(invalidSecond.body().contains("value=\"6\""));
        assertTrue(invalidSecond.body().contains("value=\"А\""));
        assertTrue(invalidSecond.body().contains("<legend>Пользователь 2</legend>"));
        String afterError = get("/").body();
        assertEquals(List.of("Яна", "Борис"), matches(NAME_PATTERN, afterError));
        assertTrue(afterError.contains("value=\"Глеб\""));
        assertTrue(afterError.contains("value=\"А\""));
        assertTrue(afterError.contains("<legend>Пользователь 2</legend>"));

        HttpResponse<String> badSize = postManual("0", "5", "Глеб", "gleb@example.org");
        assertEquals(400, badSize.statusCode());
        assertTrue(badSize.body().contains("не меньше 1"));

        HttpResponse<String> missingSize = postRaw("/load/manual",
                "id=5&name=" + encode("Глеб") + "&email=" + encode("gleb@example.org"));
        assertEquals(400, missingSize.statusCode());
        assertTrue(missingSize.body().contains("Не указано поле «Количество пользователей»."));

        assertRedirect(postManual("2",
                "5", "Глеб", "gleb@example.org",
                "6", "Вера", "vera@example.org"));
        String replaced = get("/").body();
        assertEquals(List.of("5", "6"), matches(ID_PATTERN, replaced));
        assertTrue(replaced.contains("Глеб"));
        assertTrue(replaced.contains("Вера"));
        assertFalse(replaced.contains("Яна"));
    }

    @Test
    void shouldRejectInvalidManualUserAndKeepPreviousCollection() throws Exception {
        assertRedirect(postManual("1", "2", "Анна", "anna@example.org"));
        get("/");

        HttpResponse<String> idRange = postManual("1", "0", "Виктор", "viktor@example.org");
        assertEquals(400, idRange.statusCode());
        assertTrue(idRange.body().contains("недопустимый id"));
        assertTrue(idRange.body().contains("допустимый диапазон 1-1000000"));
        assertEquals("no-store", idRange.headers().firstValue("Cache-Control").orElse(""));
        assertTrue(get("/").body().contains("Анна"));

        HttpResponse<String> badId = postManual("1", "abc", "Виктор", "viktor@example.org");
        assertEquals(400, badId.statusCode());
        assertTrue(badId.body().contains("Поле «ID» должно быть целым числом."));

        HttpResponse<String> missingId = postManual("1", "", "Виктор", "viktor@example.org");
        assertEquals(400, missingId.statusCode());
        assertTrue(missingId.body().contains("Не указано поле «ID»."));

        HttpResponse<String> badName = postManual("1", "3", "A", "viktor@example.org");
        assertEquals(400, badName.statusCode());
        assertTrue(badName.body().contains("недопустимая длина имени"));

        HttpResponse<String> badEmail = postManual("1", "3", "Виктор", "bad");
        assertEquals(400, badEmail.statusCode());
        assertTrue(badEmail.body().contains("некорректный email"));
        assertTrue(get("/").body().contains("Анна"));
    }

    @Test
    void shouldLoadRandomUsersAndValidateSize() throws Exception {
        assertRedirect(post("/load/random", form("size", "3")));

        String page = get("/").body();
        assertTrue(page.contains("Коллекция: <strong>3</strong>"));
        assertTrue(page.contains("3 записи"));
        assertTrue(page.contains("Случайные пользователи: 3 пользователя"));
        assertTrue(page.contains("id=\"tab-random\" checked"));
        assertFalse(page.contains("id=\"tab-manual\" checked"));
        assertEquals(3, countMatches(ID_PATTERN, page));

        assertRedirect(post("/load/random", form("size", "11")));
        String elevenPage = get("/").body();
        assertTrue(elevenPage.contains("Коллекция: <strong>11</strong>&nbsp;пользователей"));
        assertTrue(elevenPage.contains("11 записей"));
        assertTrue(elevenPage.contains("Случайные пользователи: 11 пользователей"));
        assertEquals(11, countMatches(ID_PATTERN, elevenPage));

        HttpResponse<String> zero = post("/load/random", form("size", "0"));
        assertEquals(400, zero.statusCode());
        assertTrue(zero.body().contains("не меньше 1"));

        HttpResponse<String> notNumber = post("/load/random", form("size", "abc"));
        assertEquals(400, notNumber.statusCode());
        assertTrue(notNumber.body().contains("целым числом"));

        HttpResponse<String> missingSize = post("/load/random", form("other", "1"));
        assertEquals(400, missingSize.statusCode());
        assertTrue(missingSize.body().contains("Не указано поле «Количество пользователей»."));

        assertEquals(11, countMatches(ID_PATTERN, get("/").body()));
    }

    @Test
    void shouldListAndLoadFileFromDataDirectory() throws Exception {
        Files.writeString(dataDir.resolve("users.txt"),
                "# блок\n4;Яна;yana@example.org\n3;Борис;boris@example.org\n"
                        + "2;Алла;alla@example.org\n5;Глеб;gleb@example.org\n",
                StandardCharsets.UTF_8);
        Files.writeString(dataDir.resolve("zz_bad.txt"), "1;Иван;bad\n", StandardCharsets.UTF_8);

        String page = get("/").body();
        assertTrue(page.contains("<option value=\"zz_bad.txt\">zz_bad.txt</option>"));
        assertTrue(page.contains("<option value=\"users.txt\" selected>users.txt</option>"));

        assertRedirect(post("/load/file", form("file", "users.txt", "size", "4")));
        String loaded = get("/").body();
        assertTrue(loaded.contains("Яна"));
        assertTrue(loaded.contains("Борис"));
        assertTrue(loaded.contains("Алла"));
        assertTrue(loaded.contains("Глеб"));
        assertTrue(loaded.contains("Файл data/users.txt · 4 пользователя"));
        assertTrue(loaded.contains("id=\"tab-file\" checked"));
        assertFalse(loaded.contains("id=\"tab-manual\" checked"));

        HttpResponse<String> invalidRecord = post("/load/file", form("file", "zz_bad.txt", "size", "1"));
        assertEquals(400, invalidRecord.statusCode());
        assertTrue(invalidRecord.body().contains("Строка 1"));
        assertTrue(invalidRecord.body().contains("некорректный email"));
        assertTrue(invalidRecord.body().contains("id=\"tab-file\" checked"));
        assertTrue(get("/").body().contains("Яна"));

        String absoluteDataDir = dataDir.toAbsolutePath().normalize().toString();
        HttpResponse<String> shortFile = post("/load/file", form("file", "users.txt", "size", "5"));
        assertEquals(500, shortFile.statusCode());
        assertTrue(shortFile.body().contains("запрошено 5"));
        assertTrue(shortFile.body().contains("data/users.txt"));
        assertFalse(shortFile.body().contains(absoluteDataDir));

        HttpResponse<String> missingFile = post("/load/file", form("file", "missing.txt", "size", "1"));
        assertEquals(500, missingFile.statusCode());
        assertTrue(missingFile.body().contains("Файл не найден"));
        assertTrue(missingFile.body().contains("data/missing.txt"));
        assertFalse(missingFile.body().contains(absoluteDataDir));

        HttpResponse<String> emptyName = post("/load/file", form("file", "", "size", "1"));
        assertEquals(400, emptyName.statusCode());
        assertTrue(emptyName.body().contains("Укажите имя файла"));
    }

    @Test
    void shouldRejectPathTraversalAndAbsolutePaths() throws Exception {
        Files.writeString(dataDir.resolve("users.txt"), "1;Анна;anna@example.org\n", StandardCharsets.UTF_8);
        Path outside = dataDir.getParent().resolve("secret_" + dataDir.getFileName() + ".txt");
        Files.writeString(outside, "9;Секрет;secret@example.org\n", StandardCharsets.UTF_8);
        try {
            HttpResponse<String> traversal = post("/load/file", form(
                    "file", "../" + outside.getFileName(), "size", "1"));
            assertEquals(400, traversal.statusCode());
            assertTrue(traversal.body().contains("Файл должен находиться внутри папки data/."));
            assertFalse(traversal.body().contains("Секрет"));

            HttpResponse<String> nestedTraversal = post("/load/file", form(
                    "file", "sub/../../" + outside.getFileName(), "size", "1"));
            assertEquals(400, nestedTraversal.statusCode());
            assertTrue(nestedTraversal.body().contains("Файл должен находиться внутри папки data/."));
            assertFalse(nestedTraversal.body().contains("Секрет"));

            HttpResponse<String> absolute = post("/load/file", form(
                    "file", outside.toAbsolutePath().toString(), "size", "1"));
            assertEquals(400, absolute.statusCode());
            assertTrue(absolute.body().contains("без абсолютного пути"));
            assertFalse(absolute.body().contains("Секрет"));

            HttpResponse<String> invalidPath = post("/load/file", form(
                    "file", "bad" + (char) 0 + "<script>.txt", "size", "1"));
            assertEquals(400, invalidPath.statusCode());
            assertTrue(invalidPath.body().contains("Недопустимый путь к файлу"));
            assertTrue(invalidPath.body().contains("&lt;script&gt;"));
            assertFalse(invalidPath.body().contains("<script>.txt"));
        } finally {
            Files.deleteIfExists(outside);
        }
    }

    @Test
    void shouldSortByFieldAndEvenOddMode() throws Exception {
        Files.writeString(dataDir.resolve("users.txt"),
                "4;Яна;yana@example.org\n3;Борис;boris@example.org\n"
                        + "2;Алла;alla@example.org\n5;Глеб;gleb@example.org\n",
                StandardCharsets.UTF_8);
        assertRedirect(post("/load/file", form("file", "users.txt", "size", "4")));
        get("/");

        assertRedirect(post("/sort", form("field", "ID", "algorithm", "BUBBLE", "mode", "even")));
        String evenPage = get("/").body();
        assertEquals(List.of("2", "3", "4", "5"), matches(ID_PATTERN, evenPage));
        assertEquals(List.of("Алла", "Борис", "Яна", "Глеб"), matches(NAME_PATTERN, evenPage));
        assertTrue(evenPage.contains("Коллекция отсортирована."));
        assertTrue(evenPage.contains("Пузырьковая сортировка · поле ID · режим «Чёт-нечёт»"));
        assertTrue(evenPage.contains("<option value=\"ID\" selected>ID</option>"));
        assertTrue(evenPage.contains("class=\"status-pill status-ready\""));
        assertTrue(evenPage.contains("form=\"sort-form\""));

        assertRedirect(post("/sort", form("field", "NAME", "algorithm", "INSERTION", "mode", "normal")));
        String normalPage = get("/").body();
        assertEquals(List.of("2", "3", "5", "4"), matches(ID_PATTERN, normalPage));
        assertEquals(List.of("Алла", "Борис", "Глеб", "Яна"), matches(NAME_PATTERN, normalPage));
        assertTrue(normalPage.contains("Сортировка вставками · поле NAME · режим «Обычная»"));
        assertTrue(normalPage.contains("<option value=\"NAME\" selected>Имя</option>"));
        assertTrue(normalPage.contains("<option value=\"INSERTION\" selected>Вставками</option>"));
        assertTrue(normalPage.contains("type=\"radio\" name=\"mode\" value=\"normal\" checked"));
    }

    @Test
    void shouldSortByEmailWithSelectionAlgorithmAndLowercaseParameters() throws Exception {
        Files.writeString(dataDir.resolve("users.txt"),
                "4;Яна;yana@example.org\n3;Борис;boris@example.org\n"
                        + "2;Алла;alla@example.org\n5;Глеб;gleb@example.org\n",
                StandardCharsets.UTF_8);
        assertRedirect(post("/load/file", form("file", "users.txt", "size", "4")));
        get("/");

        assertRedirect(post("/sort", form("field", "email", "algorithm", "selection", "mode", "normal")));
        String page = get("/").body();
        assertEquals(List.of("2", "3", "5", "4"), matches(ID_PATTERN, page));
        assertEquals(List.of("alla@example.org", "boris@example.org", "gleb@example.org", "yana@example.org"),
                matches(EMAIL_PATTERN, page));
        assertTrue(page.contains("Сортировка выбором · поле EMAIL · режим «Обычная»"));
        assertTrue(page.contains("<option value=\"EMAIL\" selected>Email</option>"));
        assertTrue(page.contains("<option value=\"SELECTION\" selected>Выбором</option>"));
        assertTrue(page.contains("type=\"radio\" name=\"mode\" value=\"normal\" checked"));
        assertTrue(page.contains("class=\"status-pill status-ready\""));

        assertRedirect(post("/save", form("filename", "results.txt")));
        get("/");
        List<String> lines = Files.readAllLines(dataDir.resolve("results.txt"), StandardCharsets.UTF_8).stream()
                .filter(line -> !line.isBlank())
                .toList();
        assertEquals(List.of(
                "# algorithm=Выбором;field=EMAIL;mode=NORMAL;size=4",
                "2;Алла;alla@example.org",
                "3;Борис;boris@example.org",
                "5;Глеб;gleb@example.org",
                "4;Яна;yana@example.org"), lines);
    }

    @Test
    void shouldValidateSortParametersAndRequireLoadedCollection() throws Exception {
        HttpResponse<String> empty = post("/sort", form("field", "ID", "algorithm", "BUBBLE", "mode", "even"));
        assertEquals(400, empty.statusCode());
        assertTrue(empty.body().contains("Сначала загрузите пользователей."));

        assertRedirect(postManual("1", "2", "Анна", "anna@example.org"));
        get("/");

        HttpResponse<String> badField = post("/sort", form("field", "UNKNOWN", "algorithm", "BUBBLE", "mode", "even"));
        assertEquals(400, badField.statusCode());
        assertTrue(badField.body().contains("Неизвестное поле сортировки."));

        HttpResponse<String> missingField = post("/sort", form("algorithm", "BUBBLE", "mode", "even"));
        assertEquals(400, missingField.statusCode());
        assertTrue(missingField.body().contains("Неизвестное поле сортировки."));

        HttpResponse<String> badAlgorithm = post("/sort", form("field", "ID", "algorithm", "QUICK", "mode", "even"));
        assertEquals(400, badAlgorithm.statusCode());
        assertTrue(badAlgorithm.body().contains("Неизвестный алгоритм сортировки."));

        HttpResponse<String> missingAlgorithm = post("/sort", form("field", "ID", "mode", "even"));
        assertEquals(400, missingAlgorithm.statusCode());
        assertTrue(missingAlgorithm.body().contains("Неизвестный алгоритм сортировки."));

        HttpResponse<String> badMode = post("/sort", form("field", "ID", "algorithm", "BUBBLE", "mode", "other"));
        assertEquals(400, badMode.statusCode());
        assertTrue(badMode.body().contains("Неизвестный режим сортировки."));

        HttpResponse<String> missingMode = post("/sort", form("field", "ID", "algorithm", "BUBBLE"));
        assertEquals(400, missingMode.statusCode());
        assertTrue(missingMode.body().contains("Неизвестный режим сортировки."));
    }

    @Test
    void shouldSaveSortedCollectionToDataFile() throws Exception {
        HttpResponse<String> withoutUsers = post("/save", form("filename", "results.txt"));
        assertEquals(400, withoutUsers.statusCode());
        assertTrue(withoutUsers.body().contains("Сначала загрузите пользователей."));

        Files.writeString(dataDir.resolve("users.txt"),
                "4;Яна;yana@example.org\n3;Борис;boris@example.org\n"
                        + "2;Алла;alla@example.org\n5;Глеб;gleb@example.org\n",
                StandardCharsets.UTF_8);
        assertRedirect(post("/load/file", form("file", "users.txt", "size", "4")));
        get("/");

        HttpResponse<String> withoutSort = post("/save", form("filename", "results.txt"));
        assertEquals(400, withoutSort.statusCode());
        assertTrue(withoutSort.body().contains("Сначала отсортируйте коллекцию."));
        assertFalse(Files.exists(dataDir.resolve("results.txt")));

        assertRedirect(post("/sort", form("field", "ID", "algorithm", "BUBBLE", "mode", "even")));
        get("/");

        Path outside = dataDir.getParent().resolve("evil_" + dataDir.getFileName() + ".txt");
        try {
            HttpResponse<String> traversal = post("/save", form("filename", "../" + outside.getFileName()));
            assertEquals(400, traversal.statusCode());
            assertTrue(traversal.body().contains("Файл должен находиться внутри папки data/."));
            assertFalse(Files.exists(outside));

            HttpResponse<String> absolute = post("/save", form("filename", outside.toAbsolutePath().toString()));
            assertEquals(400, absolute.statusCode());
            assertTrue(absolute.body().contains("без абсолютного пути"));
            assertFalse(Files.exists(outside));

            HttpResponse<String> emptyName = post("/save", form("filename", "   "));
            assertEquals(400, emptyName.statusCode());
            assertTrue(emptyName.body().contains("Укажите имя файла"));
        } finally {
            Files.deleteIfExists(outside);
        }

        assertRedirect(post("/save", form("filename", "results.txt")));
        String flashPage = get("/").body();
        assertTrue(flashPage.contains("Результат записан в файл."));
        assertTrue(flashPage.contains("data/results.txt · 4 пользователя"));
        assertTrue(flashPage.contains("<option value=\"results.txt\" selected>results.txt</option>"));
        Path saved = dataDir.resolve("results.txt");
        assertTrue(Files.exists(saved));
        List<String> lines = Files.readAllLines(saved, StandardCharsets.UTF_8).stream()
                .filter(line -> !line.isBlank())
                .toList();
        assertEquals(List.of(
                "# algorithm=Пузырьковая;field=ID;mode=EVEN;size=4",
                "2;Алла;alla@example.org",
                "3;Борис;boris@example.org",
                "4;Яна;yana@example.org",
                "5;Глеб;gleb@example.org"), lines);

        assertRedirect(post("/save", form("filename", "results.txt")));
        get("/");
        String appended = Files.readString(saved, StandardCharsets.UTF_8);
        assertEquals(2, countOccurrences(appended, "# algorithm=Пузырьковая;field=ID;mode=EVEN;size=4"));
    }

    @Test
    void shouldReturn500WithSanitizedMessageWhenSaveFails() throws Exception {
        Files.writeString(dataDir.resolve("users.txt"), "2;Анна;anna@example.org\n", StandardCharsets.UTF_8);
        assertRedirect(post("/load/file", form("file", "users.txt", "size", "1")));
        get("/");
        assertRedirect(post("/sort", form("field", "ID", "algorithm", "BUBBLE", "mode", "normal")));
        get("/");
        Files.createDirectory(dataDir.resolve("dir.txt"));

        HttpResponse<String> response = post("/save", form("filename", "dir.txt"));

        assertEquals(500, response.statusCode());
        assertTrue(response.body().contains("Не удалось сохранить результаты сортировки"));
        assertTrue(response.body().contains("data/dir.txt"));
        assertFalse(response.body().contains(dataDir.toAbsolutePath().normalize().toString()));
    }

    @Test
    void shouldResetSortAndCountAfterNewLoad() throws Exception {
        assertRedirect(postManual("1", "2", "Анна", "anna@example.org"));
        get("/");
        assertRedirect(post("/sort", form("field", "ID", "algorithm", "BUBBLE", "mode", "normal")));
        get("/");
        assertRedirect(post("/count", form(
                "id", "2", "name", "Анна", "email", "anna@example.org", "threads", "1")));

        String beforeReload = get("/").body();
        assertTrue(beforeReload.contains("<div class=\"result-number\">1</div>"));
        assertTrue(beforeReload.contains("class=\"status-pill status-ready\""));

        assertRedirect(post("/load/random", form("size", "2")));
        String afterReload = get("/").body();
        assertTrue(afterReload.contains("Случайные пользователи: 2 пользователя"));
        assertTrue(afterReload.contains("id=\"tab-random\" checked"));
        assertTrue(afterReload.contains("Коллекция: <strong>2</strong>&nbsp;пользователя"));
        assertFalse(afterReload.contains("anna@example.org"));
        assertTrue(afterReload.contains("class=\"status-pill status-pending\""));
        assertTrue(afterReload.contains("<div class=\"result-number\">—</div>"));
        assertTrue(afterReload.contains("Пока нет расчётов"));
        assertEquals(2, countMatches(ID_PATTERN, afterReload));

        HttpResponse<String> saveAfterReload = post("/save", form("filename", "results.txt"));
        assertEquals(400, saveAfterReload.statusCode());
        assertTrue(saveAfterReload.body().contains("Сначала отсортируйте коллекцию."));
        assertFalse(Files.exists(dataDir.resolve("results.txt")));
    }

    @Test
    void shouldCountOccurrencesAndShowResult() throws Exception {
        Files.writeString(dataDir.resolve("users.txt"),
                "1;Анна;anna@example.org\n1;Анна;anna@example.org\n"
                        + "2;Иван;ivan@example.org\n1;Анна;anna@example.org\n",
                StandardCharsets.UTF_8);
        assertRedirect(post("/load/file", form("file", "users.txt", "size", "4")));
        get("/");

        assertRedirect(post("/count", form(
                "id", "1", "name", "Анна", "email", "anna@example.org", "threads", "3")));
        String page = get("/").body();
        assertTrue(page.contains("<div class=\"result-number\">3</div>"));
        assertTrue(page.contains("встречается <strong>3 раз(а)</strong>"));
        assertTrue(page.contains("Подсчёт выполнен."));
        assertTrue(page.contains("value=\"Анна\""));
        assertTrue(page.contains("value=\"anna@example.org\""));
        assertTrue(page.contains("name=\"threads\" min=\"1\" value=\"3\""));

        HttpResponse<String> badThreads = post("/count", form(
                "id", "1", "name", "Анна", "email", "anna@example.org", "threads", "0"));
        assertEquals(400, badThreads.statusCode());
        assertTrue(badThreads.body().contains("не меньше 1"));

        HttpResponse<String> notNumberThreads = post("/count", form(
                "id", "1", "name", "Анна", "email", "anna@example.org", "threads", "abc"));
        assertEquals(400, notNumberThreads.statusCode());
        assertTrue(notNumberThreads.body().contains("Поле «Количество потоков» должно быть целым числом."));

        HttpResponse<String> missingThreads = post("/count", form(
                "id", "1", "name", "Анна", "email", "anna@example.org"));
        assertEquals(400, missingThreads.statusCode());
        assertTrue(missingThreads.body().contains("Не указано поле «Количество потоков»."));

        HttpResponse<String> badId = post("/count", form(
                "id", "0", "name", "Анна", "email", "anna@example.org", "threads", "1"));
        assertEquals(400, badId.statusCode());
        assertTrue(badId.body().contains("недопустимый id"));

        HttpResponse<String> badName = post("/count", form(
                "id", "1", "name", "A", "email", "anna@example.org", "threads", "1"));
        assertEquals(400, badName.statusCode());
        assertTrue(badName.body().contains("недопустимая длина имени"));

        HttpResponse<String> badEmail = post("/count", form(
                "id", "1", "name", "Анна", "email", "bad", "threads", "1"));
        assertEquals(400, badEmail.statusCode());
        assertTrue(badEmail.body().contains("некорректный email"));

        assertTrue(get("/").body().contains("<div class=\"result-number\">3</div>"));
    }

    @Test
    void shouldRequireLoadedCollectionForCount() throws Exception {
        HttpResponse<String> response = post("/count", form(
                "id", "1", "name", "Анна", "email", "anna@example.org", "threads", "1"));
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Сначала загрузите пользователей."));
    }

    @Test
    void shouldReturn404And405ForUnknownRoutesAndMethods() throws Exception {
        HttpResponse<String> notFound = get("/unknown");
        assertEquals(404, notFound.statusCode());
        assertTrue(notFound.body().contains("Страница не найдена."));

        HttpResponse<String> postUnknown = post("/unknown", form("a", "b"));
        assertEquals(404, postUnknown.statusCode());

        HttpResponse<String> getPostRoute = get("/load/random");
        assertEquals(405, getPostRoute.statusCode());
        assertEquals("POST", getPostRoute.headers().firstValue("Allow").orElse(""));
        assertTrue(getPostRoute.body().contains("Метод не поддерживается."));

        HttpResponse<String> postRoot = post("/", form("a", "b"));
        assertEquals(405, postRoot.statusCode());
        assertEquals("GET", postRoot.headers().firstValue("Allow").orElse(""));
    }

    @Test
    void shouldRejectMalformedFormEncodingWith400() throws Exception {
        HttpResponse<String> response = postRaw("/load/manual", "id=%ZZ&name=x&email=x");

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Некорректные данные формы."));
    }

    @Test
    void shouldRejectTooLargeBodyWith400() throws Exception {
        String body = "id=2&name=" + "a".repeat(65_600) + "&email=anna%40example.org";

        HttpResponse<String> response = postRaw("/load/manual", body);

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Слишком большой запрос."));
        assertEquals(0, countMatches(ID_PATTERN, get("/").body()));
    }

    @Test
    void shouldEscapeHtmlSpecialCharacters() {
        assertEquals("&lt;b&gt;Том &amp; &quot;Джерри&quot; &#39;x&#39;&lt;/b&gt;",
                PageRenderer.escape("<b>Том & \"Джерри\" 'x'</b>"));
        assertEquals("", PageRenderer.escape(null));
    }

    @Test
    void shouldEscapeDynamicValuesInRenderedPage() {
        WebService.Snapshot snapshot = new WebService.Snapshot(
                List.of(), null, List.of("a&b\".txt"), null,
                new WebService.Flash("<b>Готово</b>", "x < y & \"z\""), "file", null);

        String html = PageRenderer.render(snapshot, null);

        assertTrue(html.contains("<option value=\"a&amp;b&quot;.txt\" selected>a&amp;b&quot;.txt</option>"));
        assertTrue(html.contains("<strong>&lt;b&gt;Готово&lt;/b&gt;</strong>"));
        assertTrue(html.contains("x &lt; y &amp; &quot;z&quot;"));
        assertFalse(html.contains("<b>Готово</b>"));
        assertTrue(html.contains("id=\"tab-file\" checked"));
        assertTrue(html.contains("class=\"status-pill status-pending\""));
    }

    @Test
    void shouldParseUrlEncodedFormWithUtf8AndPlus() {
        Map<String, String> parsed = WebServer.parseForm("id=2&name=%D0%90%D0%BD%D0%BD%D0%B0&email=a%2Bb%40example.org&empty=");

        assertEquals("2", parsed.get("id"));
        assertEquals("Анна", parsed.get("name"));
        assertEquals("a+b@example.org", parsed.get("email"));
        assertEquals("", parsed.get("empty"));
    }

    @Test
    void shouldParseRepeatedFormFieldsInOrder() {
        Map<String, List<String>> parsed = WebServer.parseFormValues(
                "size=2&id=4&name=%D0%AF%D0%BD%D0%B0&email=yana%40example.org"
                        + "&id=3&name=%D0%91%D0%BE%D1%80%D0%B8%D1%81&email=boris%40example.org");

        assertEquals(List.of("2"), parsed.get("size"));
        assertEquals(List.of("4", "3"), parsed.get("id"));
        assertEquals(List.of("Яна", "Борис"), parsed.get("name"));
        assertEquals(List.of("yana@example.org", "boris@example.org"), parsed.get("email"));
    }

    @Test
    void shouldRenderManualRowsTemplateAndCountControls() {
        WebService.Snapshot snapshot = new WebService.Snapshot(
                List.of(), null, List.of(), null, null, "manual", null);

        String html = PageRenderer.render(snapshot, null);

        assertEquals(2, countOccurrences(html, "<fieldset class=\"manual-row\">"));
        assertTrue(html.contains("<template id=\"manual-row-template\">"));
        assertTrue(html.contains("name=\"size\" id=\"manual-count\" min=\"1\" max=\"100\" value=\"1\""));
        assertTrue(html.contains("<legend>Пользователь 1</legend>"));
        assertTrue(html.contains("id=\"manual-form\""));
        assertTrue(html.contains("Введённые пользователи заменят текущую коллекцию"));
    }

    @Test
    void shouldPrefillManualFormFromDraftAndEscapeValues() {
        WebService.ManualDraft draft = new WebService.ManualDraft("2", List.of(
                new WebService.ManualRow("4", "Яна", "yana@example.org"),
                new WebService.ManualRow("5", "A <b>&\"x\"", "bad@")));
        WebService.Snapshot snapshot = new WebService.Snapshot(
                List.of(), null, List.of(), null, null, "manual", draft);

        String html = PageRenderer.render(snapshot, "ошибка");

        assertTrue(html.contains("name=\"size\" id=\"manual-count\" min=\"1\" max=\"100\" value=\"2\""));
        assertTrue(html.contains("value=\"4\""));
        assertTrue(html.contains("value=\"Яна\""));
        assertTrue(html.contains("value=\"yana@example.org\""));
        assertTrue(html.contains("value=\"5\""));
        assertTrue(html.contains("value=\"A &lt;b&gt;&amp;&quot;x&quot;\""));
        assertTrue(html.contains("value=\"bad@\""));
        assertTrue(html.contains("<legend>Пользователь 2</legend>"));
        assertEquals(3, countOccurrences(html, "<fieldset class=\"manual-row\">"));
        assertFalse(html.contains("A <b>&\"x\""));
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(base.resolve(path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> post(String path, Map<String, String> form) throws Exception {
        String body = form.entrySet().stream()
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                .reduce((left, right) -> left + "&" + right)
                .orElse("");
        return postRaw(path, body);
    }

    private HttpResponse<String> postManual(String rawSize, String... idsNamesEmails) throws Exception {
        StringBuilder body = new StringBuilder("size=").append(encode(rawSize));
        for (int i = 0; i < idsNamesEmails.length; i += 3) {
            body.append("&id=").append(encode(idsNamesEmails[i]))
                    .append("&name=").append(encode(idsNamesEmails[i + 1]))
                    .append("&email=").append(encode(idsNamesEmails[i + 2]));
        }
        return postRaw("/load/manual", body.toString());
    }

    private HttpResponse<String> postRaw(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(base.resolve(path))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static Map<String, String> form(String... keysAndValues) {
        Map<String, String> result = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            result.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return result;
    }

    private static void assertRedirect(HttpResponse<String> response) {
        assertEquals(303, response.statusCode());
        assertEquals("/", response.headers().firstValue("Location").orElse(""));
    }

    private static List<String> matches(Pattern pattern, String text) {
        List<String> result = new ArrayList<>();
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            result.add(matcher.group(1));
        }
        return result;
    }

    private static int countMatches(Pattern pattern, String text) {
        return matches(pattern, text).size();
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(needle, index)) >= 0) {
            count++;
            index += needle.length();
        }
        return count;
    }
}
