package ru.project.usersorter.web;

import ru.project.usersorter.model.User;
import ru.project.usersorter.web.WebService.CountSummary;
import ru.project.usersorter.web.WebService.Flash;
import ru.project.usersorter.web.WebService.Snapshot;

import java.util.List;

/**
 * Рендерит единственную HTML-страницу приложения по согласованному макету.
 * Все динамические значения экранируются перед вставкой в разметку.
 */
final class PageRenderer {

    private static final String EXTRA_STYLE = """
            .status-pending {
                background: var(--surface-3);
                color: var(--muted);
                border: 1px solid var(--border);
            }

            .empty-cell {
                padding: 22px 14px;
                text-align: center;
                color: var(--muted);
            }

            .manual-rows {
                display: flex;
                flex-direction: column;
                gap: 12px;
            }

            .manual-row {
                display: flex;
                flex-direction: column;
                gap: 10px;
            }

            .manual-row + .manual-row {
                padding-top: 12px;
                border-top: 1px dashed var(--border);
            }

            .manual-row legend {
                margin-bottom: 0;
                font-size: 12px;
                color: var(--muted);
            }

            /* ---------- Вкладки разделов (dev-режим с тестами) ---------- */

            .page-tabs { position: relative; }

            .page-tab-labels {
                display: inline-flex;
                gap: 4px;
                padding: 4px;
                margin-bottom: 18px;
                background: var(--surface-3);
                border-radius: 11px;
                transition: background-color 0.2s ease;
            }

            .page-tab-label {
                padding: 8px 18px;
                border-radius: 8px;
                font-size: 13px;
                font-weight: 600;
                color: var(--muted);
                cursor: pointer;
                user-select: none;
                transition: background 0.15s, color 0.15s, box-shadow 0.15s;
            }

            .page-tab-label:hover { color: var(--label-strong); }

            #view-app:checked ~ .page-tab-labels label[for="view-app"],
            #view-tests:checked ~ .page-tab-labels label[for="view-tests"] {
                background: var(--surface);
                color: var(--primary);
                box-shadow: var(--shadow-pill);
            }

            #view-app:focus-visible ~ .page-tab-labels label[for="view-app"],
            #view-tests:focus-visible ~ .page-tab-labels label[for="view-tests"] {
                outline: 2px solid var(--focus-outline);
                outline-offset: 2px;
            }

            .page-panel { display: none; }

            #view-app:checked ~ .page-panels .page-panel-app,
            #view-tests:checked ~ .page-panels .page-panel-tests {
                display: block;
            }

            /* ---------- Панель тестов ---------- */

            .btn:disabled {
                opacity: 0.65;
                cursor: not-allowed;
                transform: none;
                filter: none;
            }

            .tests-toolbar {
                display: flex;
                align-items: center;
                justify-content: space-between;
                gap: 14px;
                flex-wrap: wrap;
                margin-bottom: 16px;
            }

            .tests-toolbar form { margin: 0; }
            .tests-toolbar .hint { margin: 0; flex: 1 1 240px; }

            .tests-progress {
                height: 8px;
                margin-bottom: 16px;
                border-radius: 999px;
                background: var(--surface-3);
                overflow: hidden;
            }

            .tests-progress-bar {
                width: 0;
                height: 100%;
                border-radius: inherit;
                background: linear-gradient(135deg, #5561e6, #6c5ce7);
                transition: width 0.2s ease;
            }

            .tests-summary {
                display: grid;
                grid-template-columns: repeat(4, minmax(0, 1fr));
                gap: 12px;
                margin-bottom: 18px;
            }

            .tests-stat {
                padding: 12px 14px;
                border: 1px solid var(--border);
                border-radius: 12px;
                background: var(--surface-2);
            }

            .tests-stat-value {
                font-size: 22px;
                font-weight: 800;
                line-height: 1.1;
                font-variant-numeric: tabular-nums;
            }

            .tests-stat-label {
                margin-top: 4px;
                font-size: 12px;
                color: var(--muted);
            }

            .tests-stat-passed .tests-stat-value { color: var(--success); }
            .tests-stat-failed .tests-stat-value { color: var(--danger); }
            .tests-stat-skipped .tests-stat-value { color: var(--muted); }

            .tests-error {
                margin: 0 0 16px;
                padding: 12px 14px;
                border: 1px solid var(--danger-border);
                border-radius: 12px;
                background: var(--danger-bg);
                color: var(--danger-text);
                font-family: ui-monospace, SFMono-Regular, Consolas, "Liberation Mono", monospace;
                font-size: 12px;
                line-height: 1.5;
                white-space: pre-wrap;
                word-break: break-word;
                max-height: 260px;
                overflow: auto;
            }

            .tests-list {
                display: flex;
                flex-direction: column;
                gap: 10px;
            }

            .tests-list > .hint { margin: 0; }

            .test-class {
                border: 1px solid var(--border);
                border-radius: 12px;
                background: var(--surface-2);
                overflow: hidden;
            }

            .test-class-head {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 11px 14px;
                cursor: pointer;
                user-select: none;
                list-style: none;
                transition: background-color 0.15s;
            }

            .test-class-head::-webkit-details-marker { display: none; }

            .test-class-head:hover { background: var(--surface-hover); }

            .test-class-head::before {
                content: "▸";
                flex: none;
                color: var(--muted);
                font-size: 12px;
            }

            .test-class[open] > .test-class-head::before { content: "▾"; }

            .test-class-title {
                flex: 1;
                min-width: 0;
                font-size: 13.5px;
                font-weight: 700;
                overflow-wrap: anywhere;
            }

            .test-class-meta {
                display: flex;
                align-items: center;
                justify-content: flex-end;
                gap: 8px;
                flex-wrap: wrap;
                font-size: 12px;
                font-weight: 600;
                color: var(--muted);
                white-space: nowrap;
            }

            .test-class-body {
                border-top: 1px solid var(--border);
                background: var(--card);
            }

            .test-item { border-bottom: 1px solid var(--row-border); }
            .test-item:last-child { border-bottom: 0; }

            .test-row {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 9px 14px;
            }

            .test-badge {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 4px;
                min-width: 108px;
                padding: 3px 9px;
                border-radius: 999px;
                border: 1px solid transparent;
                font-size: 11.5px;
                font-weight: 700;
                white-space: nowrap;
            }

            .test-passed {
                background: var(--success-bg);
                color: var(--success-text);
                border-color: var(--success-border);
            }

            .test-failed {
                background: var(--danger-bg);
                color: var(--danger-text);
                border-color: var(--danger-border);
            }

            .test-skipped,
            .test-pending {
                background: var(--surface-3);
                color: var(--muted);
                border-color: var(--border);
            }

            .test-running {
                background: var(--primary-soft);
                color: var(--primary-strong);
                border-color: var(--border);
            }

            .test-name {
                flex: 1;
                min-width: 0;
                font-size: 13.5px;
                overflow-wrap: anywhere;
            }

            .test-duration {
                flex: none;
                font-size: 12px;
                color: var(--muted);
                font-variant-numeric: tabular-nums;
                white-space: nowrap;
            }

            .test-error { padding: 0 14px 10px; }

            .test-error summary {
                cursor: pointer;
                font-size: 12px;
                font-weight: 600;
                color: var(--muted);
            }

            .test-error pre {
                margin: 8px 0 0;
                padding: 10px 12px;
                border-radius: 10px;
                background: var(--code-bg);
                color: var(--code-text);
                font-size: 12px;
                line-height: 1.45;
                white-space: pre-wrap;
                word-break: break-word;
                max-height: 240px;
                overflow: auto;
            }

            @media (max-width: 640px) {
                .tests-summary { grid-template-columns: repeat(2, minmax(0, 1fr)); }
                .test-row { flex-wrap: wrap; }
                .test-badge { min-width: 0; }
                .test-name { flex-basis: 100%; order: 3; }
            }
            """;

    private PageRenderer() {
    }

    static String render(Snapshot snapshot, String error) {
        return render(snapshot, error, null, false);
    }

    static String render(Snapshot snapshot, String error, TestDashboard.Snapshot tests, boolean testsTabActive) {
        StringBuilder html = new StringBuilder(32_000);
        html.append("""
                <!DOCTYPE html>
                <html lang="ru">
                <head>
                    <meta charset="utf-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <title>User Sorter — веб-интерфейс</title>
                    <script>
                """);
        html.append(WebAssets.HEAD_SCRIPT);
        html.append("""
                    </script>
                    <style>
                """);
        html.append(WebAssets.STYLE).append('\n').append(EXTRA_STYLE);
        html.append("""
                    </style>
                </head>
                <body>
                <div class="page">
                """);
        appendTopbar(html, snapshot);
        appendAlert(html, snapshot.flash(), error);
        boolean showTests = tests != null;
        if (showTests) {
            appendPageTabs(html, testsTabActive);
        }
        appendLoadCard(html, snapshot.files(), snapshot.activeTab(), snapshot.manualDraft());
        appendCollectionCard(html, snapshot.users());
        appendSortCard(html, snapshot.sort());
        appendSaveCard(html, snapshot.sort() != null && !snapshot.users().isEmpty());
        html.append("                    </div>\n");
        appendCountCard(html, snapshot.count());
        if (showTests) {
            html.append("                        </div>\n");
            appendTestsPanel(html, tests);
            html.append("                    </div>\n                </div>\n");
        }
        html.append("""
                    <footer class="footer">
                        User Sorter · учебный проект · Java 17 · работает без сторонних библиотек
                    </footer>
                </div>
                <script>
                """);
        html.append(WebAssets.TAIL_SCRIPT);
        html.append("""
                </script>
                </body>
                </html>
                """);
        return html.toString();
    }

    private static void appendPageTabs(StringBuilder html, boolean testsTabActive) {
        html.append("            <div class=\"page-tabs\">\n")
                .append("                <input class=\"tab-input\" type=\"radio\" name=\"page-view\" id=\"view-app\"")
                .append(testsTabActive ? "" : " checked")
                .append(">\n")
                .append("                <input class=\"tab-input\" type=\"radio\" name=\"page-view\" id=\"view-tests\"")
                .append(testsTabActive ? " checked" : "")
                .append(">\n")
                .append("""
                                    <div class="page-tab-labels" role="tablist" aria-label="Разделы приложения">
                                        <label class="page-tab-label" id="view-app-label" for="view-app">Приложение</label>
                                        <label class="page-tab-label" id="view-tests-label" for="view-tests">Тесты</label>
                                    </div>
                                    <div class="page-panels">
                                        <div class="page-panel page-panel-app" role="tabpanel" aria-labelledby="view-app-label">
                        """);
    }

    private static void appendTestsPanel(StringBuilder html, TestDashboard.Snapshot tests) {
        String initialHint;
        if (tests.state() == TestDashboard.State.RUNNING) {
            initialHint = "Тесты выполняются…";
        } else if (tests.state() == TestDashboard.State.FINISHED) {
            initialHint = "Загрузка результатов…";
        } else {
            initialHint = "Тесты ещё не запускались — нажмите кнопку.";
        }
        html.append("""
                                        <div class="page-panel page-panel-tests" role="tabpanel" aria-labelledby="view-tests-label">
                                            <section class="card tests-card" aria-labelledby="tests-title">
                                                <div class="card-head">
                                                    <div>
                                                        <h2 id="tests-title">Тесты</h2>
                                                        <p class="card-sub">JUnit 5 · запуск из веб-интерфейса в dev-режиме</p>
                                                    </div>
                                                    <span class="count-badge">JUnit 5</span>
                                                </div>

                                                <div class="tests-toolbar">
                                                    <form method="post" action="/tests/run" id="tests-run-form">
                                                        <button class="btn btn-primary" id="tests-run-button" type="submit">Запустить все тесты</button>
                                                    </form>
                """);
        html.append("                                                <p class=\"hint\" id=\"tests-state-hint\">")
                .append(escape(initialHint))
                .append("</p>\n");
        html.append("""
                                                </div>

                                                <div class="tests-progress" id="tests-progress" role="progressbar"
                                                     aria-label="Выполнение тестов" aria-valuemin="0" aria-valuemax="100"
                                                     aria-valuenow="0" hidden>
                                                    <div class="tests-progress-bar" id="tests-progress-bar"></div>
                                                </div>

                                                <div class="tests-summary" id="tests-summary" aria-live="polite"></div>
                                                <pre class="tests-error" id="tests-global-error" hidden></pre>
                                                <div class="tests-list" id="tests-list">
                                                    <p class="hint">Загрузка списка тестов…</p>
                                                </div>

                                                <p class="hint">Запуск доступен только в dev-режиме через <code>TestDashboardMain</code>;
                                                    обычный запуск <code>WebMain</code> эту вкладку не показывает.</p>
                                            </section>
                                        </div>
                """);
    }

    private static void appendTopbar(StringBuilder html, Snapshot snapshot) {
        int size = snapshot.users().size();
        html.append("""
                    <header class="topbar">
                        <div class="brand">
                            <div class="brand-mark" aria-hidden="true">
                                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor"
                                     stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M4 7h10M4 12h7M4 17h4"/>
                                    <path d="M17 8v10M17 18l-3-3M17 18l3-3"/>
                                </svg>
                            </div>
                            <div>
                                <h1>User Sorter</h1>
                                <p class="subtitle">Сортировка коллекции пользователей</p>
                            </div>
                        </div>
                        <div class="topbar-actions">
                            <span class="chip">Коллекция: <strong>""")
                .append(size)
                .append("</strong>&nbsp;")
                .append(WebService.usersWord(size))
                .append("""
                        </span>
                                    <button class="theme-toggle" id="theme-toggle" type="button"
                                            aria-label="Переключить тему" aria-pressed="false" title="Переключить тему">
                                        <svg class="icon-moon" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                             stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
                                        </svg>
                                        <svg class="icon-sun" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                             stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <circle cx="12" cy="12" r="4"/>
                                            <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41"/>
                                        </svg>
                                    </button>
                                </div>
                            </header>
                """);
    }

    private static void appendAlert(StringBuilder html, Flash flash, String error) {
        if (error != null) {
            html.append("            <div class=\"alert alert-error\" role=\"alert\">\n")
                    .append("                <span class=\"alert-icon\" aria-hidden=\"true\">!</span>\n")
                    .append("                <div><strong>Ошибка.</strong> ")
                    .append(escape(error))
                    .append("</div>\n")
                    .append("            </div>\n");
        } else if (flash != null) {
            html.append("            <div class=\"alert alert-success\" role=\"status\" aria-live=\"polite\">\n")
                    .append("                <span class=\"alert-icon\" aria-hidden=\"true\">✓</span>\n")
                    .append("                <div><strong>")
                    .append(escape(flash.title()))
                    .append("</strong>");
            if (flash.details() != null && !flash.details().isBlank()) {
                html.append(' ').append(escape(flash.details()));
            }
            html.append("</div>\n            </div>\n");
        }
    }

    private static void appendLoadCard(StringBuilder html, List<String> files, String activeTab,
                                       WebService.ManualDraft draft) {
        html.append("""
                    <div class="grid-top">
                        <section class="card" aria-labelledby="load-title">
                            <div class="card-head">
                                <div>
                                    <h2 id="load-title">Загрузка данных</h2>
                                    <p class="card-sub">Выберите источник — новая коллекция заменит текущую</p>
                                </div>
                            </div>

                            <div class="source-tabs">
                """);
        appendTabInput(html, "tab-manual", "manual", activeTab);
        appendTabInput(html, "tab-random", "random", activeTab);
        appendTabInput(html, "tab-file", "file", activeTab);
        html.append("""
                                <div class="tab-labels" role="tablist" aria-label="Источник данных">
                                    <label class="tab-label" for="tab-manual">Вручную</label>
                                    <label class="tab-label" for="tab-random">Случайно</label>
                                    <label class="tab-label" for="tab-file">Из файла</label>
                                </div>

                                <div class="tab-panels">
                                    <form class="tab-panel panel-manual" id="manual-form" method="post" action="/load/manual">
                                        <label class="field">
                                            <span>Количество пользователей</span>
                """);
        String draftSize = draft != null && draft.size() != null ? draft.size() : "1";
        html.append("                                            <input type=\"number\" name=\"size\" id=\"manual-count\" min=\"1\" max=\"100\" value=\"")
                .append(escape(draftSize))
                .append("\">\n                                        </label>\n")
                .append("                                        <div class=\"manual-rows\" id=\"manual-rows\">\n");
        List<WebService.ManualRow> draftRows = draft != null ? draft.rows() : List.of();
        int rowCount = Math.max(1, Math.max(parseRowCount(draft != null ? draft.size() : null), draftRows.size()));
        for (int i = 0; i < rowCount; i++) {
            WebService.ManualRow row = i < draftRows.size() ? draftRows.get(i) : new WebService.ManualRow("", "", "");
            appendManualRow(html, "Пользователь " + (i + 1), row, "                                            ");
        }
        html.append("                                        </div>\n")
                .append("                                        <template id=\"manual-row-template\">\n");
        appendManualRow(html, "Пользователь", new WebService.ManualRow("", "", ""), "                                            ");
        html.append("""
                                        </template>
                                        <button class="btn btn-primary btn-block" type="submit">Загрузить пользователей</button>
                                        <p class="hint">ID — от 1 до 1 000 000; имя — 2–50 символов; email — латиница, цифры и <code>_ . % + -</code>. Введённые пользователи заменят текущую коллекцию (до 100 за раз).</p>
                                    </form>

                                    <form class="tab-panel panel-random" method="post" action="/load/random">
                                        <label class="field">
                                            <span>Количество пользователей</span>
                                            <input type="number" name="size" min="1" value="5">
                                        </label>
                                        <button class="btn btn-outline btn-block" type="submit">Сгенерировать</button>
                                        <p class="hint">ID, имя и email генерируются случайно через <code>RandomUserDataSource</code>.</p>
                                    </form>

                                    <form class="tab-panel panel-file" method="post" action="/load/file">
                                        <label class="field">
                                            <span>Файл в папке <code>data/</code></span>
                                            <select name="file">
                """);
        if (files.isEmpty()) {
            html.append("                                <option value=\"\">Файлы не найдены в data/</option>\n");
        } else {
            for (int i = 0; i < files.size(); i++) {
                html.append("                                ")
                        .append(option(files.get(i), files.get(i), i == 0))
                        .append('\n');
            }
        }
        html.append("""
                                            </select>
                                        </label>
                                        <label class="field">
                                            <span>Сколько пользователей загрузить</span>
                                            <input type="number" name="size" min="1" value="6">
                                        </label>
                                        <button class="btn btn-outline btn-block" type="submit">Загрузить из файла</button>
                                        <p class="hint">Формат: <code>id;name;email</code> по строке на пользователя. Строки <code>#</code> и пустые пропускаются.</p>
                                    </form>
                                </div>
                            </div>
                        </section>
                """);
    }

    private static void appendManualRow(StringBuilder html, String legend, WebService.ManualRow row,
                                        String indent) {
        html.append(indent).append("<fieldset class=\"manual-row\">\n")
                .append(indent).append("    <legend>").append(escape(legend)).append("</legend>\n")
                .append(indent).append("    <label class=\"field\">\n")
                .append(indent).append("        <span>ID</span>\n")
                .append(indent).append("        <input type=\"number\" name=\"id\" min=\"1\" max=\"1000000\" placeholder=\"Например, 12\"");
        appendInputValue(html, row.id());
        html.append(">\n")
                .append(indent).append("    </label>\n")
                .append(indent).append("    <label class=\"field\">\n")
                .append(indent).append("        <span>Имя</span>\n")
                .append(indent).append("        <input type=\"text\" name=\"name\" maxlength=\"50\" placeholder=\"Например, Алексей\"");
        appendInputValue(html, row.name());
        html.append(">\n")
                .append(indent).append("    </label>\n")
                .append(indent).append("    <label class=\"field\">\n")
                .append(indent).append("        <span>Email</span>\n")
                .append(indent).append("        <input type=\"email\" name=\"email\" maxlength=\"254\" placeholder=\"alexey@example.org\"");
        appendInputValue(html, row.email());
        html.append(">\n")
                .append(indent).append("    </label>\n")
                .append(indent).append("</fieldset>\n");
    }

    private static void appendInputValue(StringBuilder html, String value) {
        if (value != null && !value.isEmpty()) {
            html.append(" value=\"").append(escape(value)).append('"');
        }
    }

    private static int parseRowCount(String rawSize) {
        if (rawSize == null) {
            return 1;
        }
        try {
            int size = Integer.parseInt(rawSize.strip());
            if (size >= 1 && size <= 100) {
                return size;
            }
        } catch (NumberFormatException ignored) {
            // некорректное количество покажем в поле ввода, строки оставим по умолчанию
        }
        return 1;
    }

    private static void appendTabInput(StringBuilder html, String id, String tab, String activeTab) {
        html.append("                                <input class=\"tab-input\" type=\"radio\" name=\"source-tab\" id=\"")
                .append(id)
                .append('"')
                .append(tab.equals(activeTab) ? " checked" : "")
                .append(">\n");
    }

    private static void appendCollectionCard(StringBuilder html, List<User> users) {
        html.append("""
                        <section class="card" aria-labelledby="collection-title">
                            <div class="card-head">
                                <div>
                                    <h2 id="collection-title">Коллекция</h2>
                                    <p class="card-sub">Пользователи в текущем порядке</p>
                                </div>
                                <span class="count-badge">""")
                .append(users.size())
                .append(' ')
                .append(recordsWord(users.size()))
                .append("""
                        </span>
                            </div>

                            <div class="table-wrap">
                                <table>
                                    <thead>
                                    <tr>
                                        <th class="num-col">#</th>
                                        <th class="id-col">ID</th>
                                        <th>Имя</th>
                                        <th>Email</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                """);
        if (users.isEmpty()) {
            html.append("                <tr><td class=\"empty-cell\" colspan=\"4\">Пока нет пользователей — загрузите коллекцию.</td></tr>\n");
        } else {
            int number = 1;
            for (User user : users) {
                boolean even = user.getId() % 2 == 0;
                html.append("                                    <tr>\n")
                        .append("                                        <td class=\"num-col\">").append(number++).append("</td>\n")
                        .append("                                        <td><span class=\"id-pill ")
                        .append(even ? "id-pill-even" : "id-pill-odd")
                        .append("\">").append(user.getId()).append("</span></td>\n")
                        .append("                                        <td>").append(escape(user.getName())).append("</td>\n")
                        .append("                                        <td class=\"email-cell\">").append(escape(user.getEmail())).append("</td>\n")
                        .append("                                    </tr>\n");
            }
        }
        html.append("""
                                    </tbody>
                                </table>
                            </div>

                            <div class="table-foot">
                                <span class="legend"><i class="dot dot-even"></i> чётные ID — отсортированы</span>
                                <span class="legend"><i class="dot dot-odd"></i> нечётные ID — остались на исходных местах</span>
                            </div>
                        </section>
                    </div>
                """);
    }

    private static void appendSortCard(StringBuilder html, WebService.SortSummary sort) {
        String field = sort != null ? sort.field() : "ID";
        String algorithm = sort != null ? sort.algorithmKey() : "BUBBLE";
        String mode = sort != null ? sort.mode() : "EVEN";

        html.append("""
                    <div class="grid-bottom">
                        <section class="card" aria-labelledby="sort-title">
                            <div class="card-head">
                                <div>
                                    <h2 id="sort-title">Сортировка</h2>
                                    <p class="card-sub">Поле → алгоритм → обычная или чёт-нечёт</p>
                                </div>
                            </div>

                            <form class="sort-form" id="sort-form" method="post" action="/sort">
                                <label class="field">
                                    <span>Поле сортировки</span>
                                    <select name="field">
                """)
                .append(option("ID", "ID", "ID".equals(field))).append('\n')
                .append("                                        ").append(option("NAME", "Имя", "NAME".equals(field))).append('\n')
                .append("                                        ").append(option("EMAIL", "Email", "EMAIL".equals(field))).append('\n')
                .append("""
                                    </select>
                                </label>

                                <label class="field">
                                    <span>Алгоритм</span>
                                    <select name="algorithm">
                """)
                .append(option("BUBBLE", "Пузырьковая", "BUBBLE".equals(algorithm))).append('\n')
                .append("                                        ").append(option("INSERTION", "Вставками", "INSERTION".equals(algorithm))).append('\n')
                .append("                                        ").append(option("SELECTION", "Выбором", "SELECTION".equals(algorithm))).append('\n')
                .append("""
                                    </select>
                                </label>

                                <fieldset class="field">
                                    <legend>Режим</legend>
                                    <div class="segmented">
                                        <label>
                """)
                .append("                                            <input type=\"radio\" name=\"mode\" value=\"normal\"")
                .append("normal".equalsIgnoreCase(mode) ? " checked" : "")
                .append(">\n")
                .append("                                            <span>Обычная</span>\n")
                .append("                                        </label>\n")
                .append("                                        <label>\n")
                .append("                                            <input type=\"radio\" name=\"mode\" value=\"even\"")
                .append("even".equalsIgnoreCase(mode) ? " checked" : "")
                .append(">\n")
                .append("                                            <span>Чёт-нечёт</span>\n")
                .append("                                        </label>\n")
                .append("""
                                    </div>
                                </fieldset>
                            </form>

                            <div class="form-actions">
                                <p class="hint">В режиме «Чёт-нечёт» сортируются только пользователи с чётным ID, нечётные остаются на своих местах.</p>
                                <button class="btn btn-primary" type="submit" form="sort-form">Отсортировать</button>
                            </div>
                        </section>
                """);
    }

    private static void appendSaveCard(StringBuilder html, boolean ready) {
        html.append("""
                        <section class="card save-card" aria-labelledby="save-title">
                            <div class="card-head">
                                <div>
                                    <h2 id="save-title">Запись результата</h2>
                                    <p class="card-sub">Дозапись блока в конец файла</p>
                                </div>
                                <span class="status-pill""")
                .append(' ')
                .append(ready ? "status-ready" : "status-pending")
                .append("\">")
                .append(ready ? "Готово к записи" : "Сначала отсортируйте")
                .append("""
                </span>
                            </div>

                            <form method="post" action="/save">
                                <label class="field">
                                    <span>Файл</span>
                                    <span class="input-prefix">
                                        <span class="prefix">data/</span>
                                        <input type="text" name="filename" value="results.txt">
                                    </span>
                                </label>
                                <button class="btn btn-dark btn-block" type="submit" style="margin-top: 12px;">Записать результат</button>
                            </form>

                            <p class="hint">
                                В файл добавится заголовок
                                <code># algorithm=...;field=...;mode=...;size=...</code>,
                                строки <code>id;name;email</code> и пустая строка.
                                После новой загрузки данных кнопка снова попросит сначала отсортировать коллекцию.
                            </p>
                        </section>
                """);
    }

    private static void appendCountCard(StringBuilder html, CountSummary count) {
        String id = "3";
        String name = "Иван";
        String email = "ivan@example.org";
        String threads = "4";
        if (count != null) {
            id = Integer.toString(count.target().getId());
            name = count.target().getName();
            email = count.target().getEmail();
            threads = Integer.toString(count.threads());
        }
        html.append("            <section class=\"card count-card\" aria-labelledby=\"count-title\">\n")
                .append("                <div class=\"card-head\">\n")
                .append("                    <div>\n")
                .append("                        <h2 id=\"count-title\">Подсчёт вхождений</h2>\n")
                .append("                        <p class=\"card-sub\">Многопоточно, сравнение через <code>User.equals</code> — по всем трём полям</p>\n")
                .append("                    </div>\n")
                .append("                </div>\n")
                .append("                <div class=\"count-layout\">\n")
                .append("                    <form class=\"count-form\" method=\"post\" action=\"/count\">\n")
                .append("                        <label class=\"field\">\n")
                .append("                            <span>ID</span>\n")
                .append("                            <input type=\"number\" name=\"id\" min=\"1\" max=\"1000000\" value=\"")
                .append(escape(id))
                .append("\">\n")
                .append("                        </label>\n")
                .append("                        <label class=\"field\">\n")
                .append("                            <span>Имя</span>\n")
                .append("                            <input type=\"text\" name=\"name\" maxlength=\"50\" value=\"")
                .append(escape(name))
                .append("\">\n")
                .append("                        </label>\n")
                .append("                        <label class=\"field field-wide\">\n")
                .append("                            <span>Email</span>\n")
                .append("                            <input type=\"email\" name=\"email\" maxlength=\"254\" value=\"")
                .append(escape(email))
                .append("\">\n")
                .append("                        </label>\n")
                .append("                        <label class=\"field\">\n")
                .append("                            <span>Потоков</span>\n")
                .append("                            <input type=\"number\" name=\"threads\" min=\"1\" value=\"")
                .append(escape(threads))
                .append("\">\n")
                .append("                        </label>\n")
                .append("                        <div class=\"count-action\">\n")
                .append("                            <button class=\"btn btn-primary\" type=\"submit\">Посчитать</button>\n")
                .append("                        </div>\n")
                .append("                    </form>\n")
                .append("                    <div class=\"result-box\" role=\"status\">\n")
                .append("                        <div class=\"result-number\">")
                .append(count != null ? Long.toString(count.total()) : "—")
                .append("</div>\n")
                .append("                        <div class=\"result-text\">\n")
                .append("                            <span class=\"result-label\">Результат</span>\n");
        if (count != null) {
            html.append("                            <p>Пользователь <code>")
                    .append(escape(count.target().toString()))
                    .append("</code> встречается <strong>")
                    .append(count.total())
                    .append(" раз(а)</strong></p>\n");
        } else {
            html.append("                            <p>Пока нет расчётов — введите пользователя и нажмите «Посчитать».</p>\n");
        }
        html.append("                        </div>\n")
                .append("                    </div>\n")
                .append("                </div>\n")
                .append("            </section>\n");
    }

    private static String option(String value, String label, boolean selected) {
        return "<option value=\"" + escape(value) + "\"" + (selected ? " selected" : "") + ">"
                + escape(label) + "</option>";
    }

    private static String recordsWord(int count) {
        int mod100 = Math.abs(count) % 100;
        int mod10 = mod100 % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return "записей";
        }
        if (mod10 == 1) {
            return "запись";
        }
        if (mod10 >= 2 && mod10 <= 4) {
            return "записи";
        }
        return "записей";
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder result = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&' -> result.append("&amp;");
                case '<' -> result.append("&lt;");
                case '>' -> result.append("&gt;");
                case '"' -> result.append("&quot;");
                case '\'' -> result.append("&#39;");
                default -> result.append(c);
            }
        }
        return result.toString();
    }
}
