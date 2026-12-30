package ru.project.usersorter.web;

final class WebAssets {

    private WebAssets() {
    }

    static final String STYLE = """
                * { box-sizing: border-box; }

                :root {
                    color-scheme: light;

                    --bg: #f5f7fb;
                    --glow-1: #e5e8ff;
                    --glow-2: #dff5ee;
                    --card: #ffffff;
                    --text: #1b2438;
                    --muted: #687389;
                    --border: #e2e8f2;
                    --border-strong: #d5dce8;
                    --label: #3d475c;
                    --label-strong: #344056;
                    --surface: #ffffff;
                    --input-bg: #ffffff;
                    --surface-2: #f8faff;
                    --surface-3: #eef1f7;
                    --surface-hover: #fafbff;
                    --code-bg: #f1f4fa;
                    --code-text: #33405a;
                    --row-border: #edf1f7;
                    --faint: #9aa3b5;
                    --primary: #4f5bd5;
                    --primary-soft: #eef0ff;
                    --primary-strong: #4650c9;
                    --focus-border: #8b93ef;
                    --focus-ring: rgba(79, 91, 213, 0.15);
                    --focus-outline: rgba(79, 91, 213, 0.55);
                    --success: #0b8a5f;
                    --success-bg: #e7f7ef;
                    --success-border: #b7e6d1;
                    --success-text: #086344;
                    --danger: #b42318;
                    --danger-bg: #fef3f2;
                    --danger-border: #fecdca;
                    --danger-text: #912018;
                    --pill-odd-bg: #f1f4f9;
                    --pill-odd-text: #5c667a;
                    --dot-odd: #a8b1c4;
                    --result-border: #dfe4fb;
                    --result-bg-1: #f3f5ff;
                    --result-bg-2: #eef9f5;
                    --result-text: #2a3448;
                    --footer: #8a94a8;
                    --outline-bg: #ffffff;
                    --outline-hover-border: #aeb8cc;
                    --btn-dark-bg: #1f2a44;
                    --btn-dark-hover: #2a3756;
                    --prefix-bg: #f4f6fb;
                    --shadow-card: 0 1px 2px rgba(16, 24, 40, 0.04), 0 10px 28px -20px rgba(16, 24, 40, 0.22);
                    --shadow-soft: 0 1px 2px rgba(16, 24, 40, 0.04);
                    --shadow-pill: 0 1px 3px rgba(16, 24, 40, 0.12);
                }

                :root[data-theme="dark"] {
                    color-scheme: dark;

                    --bg: #0f1320;
                    --glow-1: #1a2250;
                    --glow-2: #0f3833;
                    --card: #161c2d;
                    --text: #e6ebf7;
                    --muted: #8c97b0;
                    --border: #283149;
                    --border-strong: #34405d;
                    --label: #c3cce0;
                    --label-strong: #d2d9ea;
                    --surface: #212a44;
                    --input-bg: #111726;
                    --surface-2: #131a2b;
                    --surface-3: #0d1220;
                    --surface-hover: #1b233b;
                    --code-bg: #222b45;
                    --code-text: #c8d3f0;
                    --row-border: #212a40;
                    --faint: #6d7891;
                    --primary: #8f9cff;
                    --primary-soft: #262e5c;
                    --primary-strong: #aab4ff;
                    --focus-border: #7c88ef;
                    --focus-ring: rgba(124, 136, 239, 0.28);
                    --focus-outline: rgba(143, 156, 255, 0.6);
                    --success: #34c48b;
                    --success-bg: #103026;
                    --success-border: #1c5741;
                    --success-text: #86e5bd;
                    --danger: #f0685c;
                    --danger-bg: #34181a;
                    --danger-border: #5e2a2a;
                    --danger-text: #ffb0a8;
                    --pill-odd-bg: #222a40;
                    --pill-odd-text: #9aa6c2;
                    --dot-odd: #5f6b87;
                    --result-border: #2c355c;
                    --result-bg-1: #1d2547;
                    --result-bg-2: #152f31;
                    --result-text: #cdd6ea;
                    --footer: #6f7a93;
                    --outline-bg: #1c243b;
                    --outline-hover-border: #4a5878;
                    --btn-dark-bg: #2f3b63;
                    --btn-dark-hover: #3a4878;
                    --prefix-bg: #1a2138;
                    --shadow-card: 0 1px 2px rgba(0, 0, 0, 0.35), 0 12px 30px -20px rgba(0, 0, 0, 0.7);
                    --shadow-soft: 0 1px 2px rgba(0, 0, 0, 0.3);
                    --shadow-pill: 0 1px 3px rgba(0, 0, 0, 0.4);
                }

                html, body { margin: 0; padding: 0; }

                body {
                    min-height: 100vh;
                    font-family: "Segoe UI", system-ui, -apple-system, "Helvetica Neue", Arial, sans-serif;
                    font-size: 14px;
                    line-height: 1.45;
                    color: var(--text);
                    -webkit-font-smoothing: antialiased;
                    background:
                        radial-gradient(1100px 520px at 8% -10%, var(--glow-1) 0%, transparent 60%),
                        radial-gradient(900px 460px at 100% 0%, var(--glow-2) 0%, transparent 55%),
                        var(--bg);
                    transition: background-color 0.2s ease, color 0.2s ease;
                }

                .page {
                    max-width: 1180px;
                    margin: 0 auto;
                    padding: 32px 24px 48px;
                }

                /* ---------- Шапка ---------- */

                .topbar {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    gap: 16px;
                    margin-bottom: 22px;
                }

                .brand {
                    display: flex;
                    align-items: center;
                    gap: 14px;
                }

                .brand-mark {
                    width: 46px;
                    height: 46px;
                    border-radius: 14px;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    color: #ffffff;
                    background: linear-gradient(135deg, #5561e6, #6c5ce7 60%, #8b5cf6);
                    box-shadow: 0 10px 20px -10px rgba(84, 92, 230, 0.75);
                    flex: none;
                }

                h1 {
                    margin: 0;
                    font-size: 22px;
                    font-weight: 800;
                    letter-spacing: -0.02em;
                }

                .subtitle {
                    margin: 2px 0 0;
                    font-size: 13px;
                    color: var(--muted);
                }

                .topbar-actions {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    flex-wrap: wrap;
                }

                .chip {
                    display: inline-flex;
                    align-items: center;
                    gap: 6px;
                    padding: 8px 14px;
                    border-radius: 999px;
                    background: var(--surface);
                    border: 1px solid var(--border);
                    font-size: 13px;
                    font-weight: 600;
                    color: var(--label);
                    box-shadow: var(--shadow-soft);
                    white-space: nowrap;
                    transition: background-color 0.2s ease, border-color 0.2s ease, color 0.2s ease;
                }

                .chip strong { color: var(--primary); }

                /* ---------- Переключатель темы ---------- */

                .theme-toggle {
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    width: 38px;
                    height: 38px;
                    padding: 0;
                    border-radius: 999px;
                    border: 1px solid var(--border);
                    background: var(--surface);
                    color: var(--label);
                    cursor: pointer;
                    flex: none;
                    box-shadow: var(--shadow-soft);
                    transition: background-color 0.15s, border-color 0.15s, color 0.15s, transform 0.1s;
                }

                .theme-toggle:hover {
                    border-color: var(--border-strong);
                    color: var(--primary);
                    transform: translateY(-1px);
                }

                .theme-toggle:active { transform: translateY(0); }

                .theme-toggle:focus-visible {
                    outline: 2px solid var(--focus-outline);
                    outline-offset: 2px;
                }

                .theme-toggle svg {
                    width: 18px;
                    height: 18px;
                    display: block;
                }

                .theme-toggle .icon-sun { display: none; }
                .theme-toggle .icon-moon { display: block; }

                :root[data-theme="dark"] .theme-toggle .icon-sun { display: block; }
                :root[data-theme="dark"] .theme-toggle .icon-moon { display: none; }

                /* ---------- Плашки-сообщения ---------- */

                .alert {
                    display: flex;
                    align-items: flex-start;
                    gap: 12px;
                    padding: 13px 16px;
                    border-radius: 12px;
                    font-size: 14px;
                    line-height: 1.45;
                    border: 1px solid transparent;
                    margin-bottom: 20px;
                }

                .alert-success {
                    background: var(--success-bg);
                    border-color: var(--success-border);
                    color: var(--success-text);
                }

                .alert-error {
                    background: var(--danger-bg);
                    border-color: var(--danger-border);
                    color: var(--danger-text);
                }

                .alert-icon {
                    width: 24px;
                    height: 24px;
                    border-radius: 50%;
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    flex: none;
                    font-size: 13px;
                    font-weight: 800;
                    color: #ffffff;
                    background: var(--success);
                    margin-top: 1px;
                }

                .alert-error .alert-icon { background: var(--danger); }
                .alert strong { font-weight: 700; }

                /* ---------- Сетка ---------- */

                .grid-top {
                    display: grid;
                    grid-template-columns: 380px minmax(0, 1fr);
                    gap: 20px;
                    align-items: start;
                }

                .grid-bottom {
                    display: grid;
                    grid-template-columns: minmax(0, 1.25fr) minmax(0, 0.75fr);
                    gap: 20px;
                    align-items: start;
                    margin-top: 20px;
                }

                .count-card { margin-top: 20px; }

                /* ---------- Карточки ---------- */

                .card {
                    background: var(--card);
                    border: 1px solid var(--border);
                    border-radius: 16px;
                    padding: 22px;
                    box-shadow: var(--shadow-card);
                    transition: background-color 0.2s ease, border-color 0.2s ease;
                }

                .card-head {
                    display: flex;
                    align-items: flex-start;
                    justify-content: space-between;
                    gap: 12px;
                    margin-bottom: 16px;
                }

                .card-head h2 {
                    margin: 0;
                    font-size: 16px;
                    font-weight: 700;
                    letter-spacing: -0.01em;
                }

                .card-sub {
                    margin: 3px 0 0;
                    font-size: 12.5px;
                    color: var(--muted);
                }

                .count-badge,
                .status-pill {
                    display: inline-flex;
                    align-items: center;
                    padding: 5px 10px;
                    border-radius: 999px;
                    font-size: 12px;
                    font-weight: 700;
                    white-space: nowrap;
                }

                .count-badge {
                    background: var(--primary-soft);
                    color: var(--primary-strong);
                }

                .status-ready {
                    background: var(--success-bg);
                    color: var(--success);
                    border: 1px solid var(--success-border);
                }

                /* ---------- Поля и кнопки ---------- */

                .field {
                    display: flex;
                    flex-direction: column;
                    gap: 6px;
                    font-size: 12.5px;
                    font-weight: 600;
                    color: var(--label);
                    min-width: 0;
                }

                input,
                select {
                    width: 100%;
                    height: 42px;
                    padding: 0 12px;
                    border: 1px solid var(--border-strong);
                    border-radius: 10px;
                    background: var(--input-bg);
                    color: var(--text);
                    font: inherit;
                    font-size: 14px;
                    font-weight: 400;
                    transition: border-color 0.15s, box-shadow 0.15s, background-color 0.2s ease, color 0.2s ease;
                }

                input::placeholder { color: var(--faint); }

                input:focus,
                select:focus {
                    outline: none;
                    border-color: var(--focus-border);
                    box-shadow: 0 0 0 3px var(--focus-ring);
                }

                fieldset {
                    border: 0;
                    margin: 0;
                    padding: 0;
                    min-width: 0;
                }

                legend {
                    padding: 0;
                    margin-bottom: 6px;
                    font-size: 12.5px;
                    font-weight: 600;
                    color: var(--label);
                }

                .btn {
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    gap: 8px;
                    height: 42px;
                    padding: 0 18px;
                    border-radius: 10px;
                    border: 1px solid transparent;
                    font: inherit;
                    font-size: 14px;
                    font-weight: 600;
                    cursor: pointer;
                    white-space: nowrap;
                    transition: background 0.15s, border-color 0.15s, filter 0.15s, transform 0.06s;
                }

                .btn:active { transform: translateY(1px); }

                .btn-primary {
                    color: #ffffff;
                    background: linear-gradient(135deg, #5561e6, #6c5ce7);
                    box-shadow: 0 8px 16px -8px rgba(84, 92, 230, 0.7);
                }

                .btn-primary:hover { filter: brightness(1.06); }

                .btn-outline {
                    color: var(--label-strong);
                    background: var(--outline-bg);
                    border-color: var(--border-strong);
                }

                .btn-outline:hover {
                    background: var(--surface-hover);
                    border-color: var(--outline-hover-border);
                }

                .btn-dark {
                    color: #ffffff;
                    background: var(--btn-dark-bg);
                }

                .btn-dark:hover { background: var(--btn-dark-hover); }

                .btn-block { width: 100%; }

                .hint {
                    margin: 10px 0 0;
                    font-size: 12.5px;
                    line-height: 1.5;
                    color: var(--muted);
                }

                code {
                    font-family: ui-monospace, SFMono-Regular, Consolas, "Liberation Mono", monospace;
                    font-size: 0.92em;
                    padding: 2px 5px;
                    border-radius: 5px;
                    background: var(--code-bg);
                    color: var(--code-text);
                }

                /* ---------- Вкладки источника данных ---------- */

                .source-tabs { position: relative; }

                .tab-input {
                    position: absolute;
                    opacity: 0;
                    pointer-events: none;
                }

                .tab-labels {
                    display: grid;
                    grid-template-columns: repeat(3, 1fr);
                    gap: 4px;
                    padding: 4px;
                    background: var(--surface-3);
                    border-radius: 11px;
                    transition: background-color 0.2s ease;
                }

                .tab-label {
                    text-align: center;
                    padding: 8px 6px;
                    border-radius: 8px;
                    font-size: 13px;
                    font-weight: 600;
                    color: var(--muted);
                    cursor: pointer;
                    user-select: none;
                    transition: background 0.15s, color 0.15s, box-shadow 0.15s;
                }

                .tab-label:hover { color: var(--label-strong); }

                #tab-manual:checked ~ .tab-labels label[for="tab-manual"],
                #tab-random:checked ~ .tab-labels label[for="tab-random"],
                #tab-file:checked ~ .tab-labels label[for="tab-file"] {
                    background: var(--surface);
                    color: var(--primary);
                    box-shadow: var(--shadow-pill);
                }

                #tab-manual:focus-visible ~ .tab-labels label[for="tab-manual"],
                #tab-random:focus-visible ~ .tab-labels label[for="tab-random"],
                #tab-file:focus-visible ~ .tab-labels label[for="tab-file"] {
                    outline: 2px solid var(--focus-outline);
                    outline-offset: 2px;
                }

                .tab-panels { margin-top: 16px; }

                .tab-panel { display: none; }

                #tab-manual:checked ~ .tab-panels .panel-manual,
                #tab-random:checked ~ .tab-panels .panel-random,
                #tab-file:checked ~ .tab-panels .panel-file {
                    display: flex;
                    flex-direction: column;
                    gap: 12px;
                }

                /* ---------- Таблица коллекции ---------- */

                .table-wrap {
                    border: 1px solid var(--border);
                    border-radius: 12px;
                    overflow-x: auto;
                }

                table {
                    width: 100%;
                    border-collapse: collapse;
                    font-size: 14px;
                }

                thead th {
                    padding: 11px 14px;
                    text-align: left;
                    font-size: 11.5px;
                    font-weight: 700;
                    letter-spacing: 0.06em;
                    text-transform: uppercase;
                    color: var(--muted);
                    background: var(--surface-2);
                    border-bottom: 1px solid var(--border);
                    white-space: nowrap;
                }

                tbody td {
                    padding: 11px 14px;
                    border-bottom: 1px solid var(--row-border);
                    vertical-align: middle;
                }

                tbody tr:last-child td { border-bottom: 0; }
                tbody tr:hover { background: var(--surface-hover); }

                .num-col {
                    width: 44px;
                    color: var(--faint);
                    font-variant-numeric: tabular-nums;
                }

                .id-col { width: 92px; }

                .id-pill {
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    min-width: 40px;
                    padding: 3px 10px;
                    border-radius: 999px;
                    font-size: 12.5px;
                    font-weight: 700;
                    font-variant-numeric: tabular-nums;
                }

                .id-pill-even {
                    background: var(--primary-soft);
                    color: var(--primary-strong);
                }

                .id-pill-odd {
                    background: var(--pill-odd-bg);
                    color: var(--pill-odd-text);
                }

                .email-cell { color: var(--label); }

                .table-foot {
                    display: flex;
                    flex-wrap: wrap;
                    gap: 8px 18px;
                    margin-top: 12px;
                    font-size: 12px;
                    color: var(--muted);
                }

                .legend {
                    display: inline-flex;
                    align-items: center;
                    gap: 7px;
                }

                .dot {
                    width: 8px;
                    height: 8px;
                    border-radius: 50%;
                    flex: none;
                }

                .dot-even { background: var(--primary); }
                .dot-odd { background: var(--dot-odd); }

                /* ---------- Сортировка ---------- */

                .sort-form {
                    display: grid;
                    grid-template-columns: repeat(3, minmax(0, 1fr));
                    gap: 14px;
                }

                .form-actions {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    gap: 14px;
                    flex-wrap: wrap;
                    margin-top: 16px;
                }

                .form-actions .hint { margin: 0; flex: 1 1 240px; }

                .segmented {
                    display: inline-flex;
                    gap: 4px;
                    padding: 4px;
                    background: var(--surface-3);
                    border-radius: 10px;
                    width: 100%;
                }

                .segmented label {
                    position: relative;
                    flex: 1;
                    cursor: pointer;
                    min-width: 0;
                }

                .segmented input {
                    position: absolute;
                    opacity: 0;
                    pointer-events: none;
                }

                .segmented span {
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    height: 32px;
                    padding: 0 10px;
                    border-radius: 7px;
                    font-size: 13px;
                    font-weight: 600;
                    color: var(--muted);
                    white-space: nowrap;
                    transition: background 0.15s, color 0.15s, box-shadow 0.15s;
                }

                .segmented input:checked + span {
                    background: var(--surface);
                    color: var(--primary);
                    box-shadow: var(--shadow-pill);
                }

                .segmented input:focus-visible + span {
                    outline: 2px solid var(--focus-outline);
                    outline-offset: 2px;
                }

                /* ---------- Запись в файл ---------- */

                .input-prefix {
                    display: flex;
                    align-items: stretch;
                    border: 1px solid var(--border-strong);
                    border-radius: 10px;
                    overflow: hidden;
                    background: var(--input-bg);
                }

                .input-prefix:focus-within {
                    border-color: var(--focus-border);
                    box-shadow: 0 0 0 3px var(--focus-ring);
                }

                .input-prefix .prefix {
                    display: flex;
                    align-items: center;
                    padding: 0 10px;
                    background: var(--prefix-bg);
                    border-right: 1px solid var(--border);
                    font-size: 13px;
                    font-weight: 500;
                    color: var(--muted);
                }

                .input-prefix input {
                    height: 40px;
                    border: 0;
                    border-radius: 0;
                    box-shadow: none;
                }

                .save-card form { margin-top: 2px; }

                /* ---------- Подсчёт вхождений ---------- */

                .count-layout {
                    display: grid;
                    grid-template-columns: minmax(0, 1fr) 330px;
                    gap: 20px;
                    align-items: center;
                }

                .count-form {
                    display: grid;
                    grid-template-columns: 92px minmax(0, 0.9fr) minmax(0, 1.25fr) 92px auto;
                    gap: 12px;
                    align-items: end;
                }

                .result-box {
                    display: flex;
                    align-items: center;
                    gap: 14px;
                    padding: 16px;
                    border-radius: 14px;
                    border: 1px solid var(--result-border);
                    background: linear-gradient(135deg, var(--result-bg-1), var(--result-bg-2));
                    transition: background-color 0.2s ease, border-color 0.2s ease;
                }

                .result-number {
                    width: 54px;
                    height: 54px;
                    border-radius: 14px;
                    flex: none;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    background: var(--surface);
                    color: var(--primary);
                    font-size: 22px;
                    font-weight: 800;
                    box-shadow: 0 6px 14px -8px rgba(79, 91, 213, 0.55);
                }

                .result-label {
                    font-size: 11px;
                    font-weight: 700;
                    letter-spacing: 0.06em;
                    text-transform: uppercase;
                    color: var(--muted);
                }

                .result-text p {
                    margin: 4px 0 0;
                    font-size: 13px;
                    line-height: 1.5;
                    color: var(--result-text);
                }

                .footer {
                    margin-top: 26px;
                    text-align: center;
                    font-size: 12px;
                    color: var(--footer);
                }

                /* ---------- Адаптив ---------- */

                @media (max-width: 980px) {
                    .grid-top,
                    .grid-bottom,
                    .count-layout {
                        grid-template-columns: 1fr;
                    }

                    .count-form {
                        grid-template-columns: repeat(2, minmax(0, 1fr));
                    }

                    .count-form .field-wide { grid-column: 1 / -1; }
                    .count-form .count-action { grid-column: 1 / -1; }
                    .count-form .count-action .btn { width: 100%; }
                }

                @media (max-width: 640px) {
                    .page { padding: 20px 14px 32px; }

                    .topbar {
                        flex-direction: column;
                        align-items: flex-start;
                    }

                    .topbar-actions {
                        width: 100%;
                        justify-content: space-between;
                    }

                    .sort-form { grid-template-columns: 1fr; }
                    .card { padding: 18px; }
                    .form-actions .btn { width: 100%; }
                }

        """;

    static final String HEAD_SCRIPT = """
                // Тема применяется до отрисовки страницы, чтобы не было вспышки светлой темы.
                (function () {
                    try {
                        var saved = localStorage.getItem('usersorter-theme');
                        var prefersDark = window.matchMedia
                            && window.matchMedia('(prefers-color-scheme: dark)').matches;
                        if (saved === 'dark' || (!saved && prefersDark)) {
                            document.documentElement.setAttribute('data-theme', 'dark');
                        }
                    } catch (e) {
                        // localStorage может быть недоступен при открытии файла напрямую (file://)
                    }
                })();

        """;

    static final String TAIL_SCRIPT = """
            // Переключатель светлой и тёмной темы.
            (function () {
                const STORAGE_KEY = 'usersorter-theme';
                const root = document.documentElement;
                const toggle = document.getElementById('theme-toggle');
                if (!toggle) {
                    return;
                }
                function applyTheme(theme) {
                    const isDark = theme === 'dark';
                    if (isDark) {
                        root.setAttribute('data-theme', 'dark');
                    } else {
                        root.removeAttribute('data-theme');
                    }
                    const label = isDark ? 'Включить светлую тему' : 'Включить тёмную тему';
                    toggle.setAttribute('aria-label', label);
                    toggle.setAttribute('title', label);
                    toggle.setAttribute('aria-pressed', String(isDark));
                }
                applyTheme(root.getAttribute('data-theme') === 'dark' ? 'dark' : 'light');
                toggle.addEventListener('click', () => {
                    const next = root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
                    applyTheme(next);
                    try {
                        localStorage.setItem(STORAGE_KEY, next);
                    } catch (e) {
                        // localStorage может быть недоступен при открытии файла напрямую (file://)
                    }
                });
            })();

            // Ручной ввод: количество пользователей и строки ID / Имя / Email.
            (function () {
                const MAX_ROWS = 100;
                const form = document.getElementById('manual-form');
                const countInput = document.getElementById('manual-count');
                const rows = document.getElementById('manual-rows');
                const template = document.getElementById('manual-row-template');
                if (!form || !countInput || !rows || !template) {
                    return;
                }
                function normalizedCount() {
                    const parsed = parseInt(countInput.value, 10);
                    if (isNaN(parsed) || parsed < 1) {
                        return 1;
                    }
                    return Math.min(MAX_ROWS, parsed);
                }
                function refresh(forceInput) {
                    const count = normalizedCount();
                    if (forceInput || String(count) !== countInput.value) {
                        countInput.value = String(count);
                    }
                    while (rows.children.length > count) {
                        rows.removeChild(rows.lastElementChild);
                    }
                    while (rows.children.length < count) {
                        const index = rows.children.length + 1;
                        const fragment = template.content.cloneNode(true);
                        const legend = fragment.querySelector('legend');
                        if (legend) {
                            legend.textContent = 'Пользователь ' + index;
                        }
                        rows.appendChild(fragment);
                    }
                }
                countInput.addEventListener('input', () => {
                    const parsed = parseInt(countInput.value, 10);
                    if (!isNaN(parsed) && parsed >= 1) {
                        refresh(false);
                    }
                });
                countInput.addEventListener('change', () => refresh(true));
                function checkId(value) {
                    const trimmed = value.trim();
                    if (trimmed === '') {
                        return 'Не указано поле «ID».';
                    }
                    if (!/^[+-]?\\d+$/.test(trimmed)) {
                        return 'Поле «ID» должно быть целым числом.';
                    }
                    const number = Number(trimmed);
                    if (number < 1 || number > 1000000) {
                        return 'недопустимый id, допустимый диапазон 1-1000000';
                    }
                    return '';
                }
                function checkName(value) {
                    const trimmed = value.trim();
                    if (!/[A-Za-zА-Яа-яЁё]/.test(trimmed)) {
                        return 'имя не может быть пустым и должно содержать хотя бы одну букву';
                    }
                    if (trimmed.length < 2 || trimmed.length > 50) {
                        return 'недопустимая длина имени, допустимая длина 2-50 символов';
                    }
                    if (!/^[A-Za-zА-Яа-яЁё -]+$/.test(trimmed)) {
                        return 'имя содержит недопустимые символы, допустимы: буквы (кир. и лат.), пробел и дефис';
                    }
                    return '';
                }
                function checkEmail(value) {
                    const trimmed = value.trim();
                    if (trimmed === '') {
                        return 'email не может быть пустой';
                    }
                    if (trimmed.length > 254) {
                        return 'недопустимая длина email, допустимая длина 6-254 символа';
                    }
                    if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$/.test(trimmed)) {
                        return 'некорректный email: ожидается формат name@example.com (латиница, цифры, _.%+-; после последней точки - минимум 2 буквы)';
                    }
                    return '';
                }
                function validateRow(row) {
                    const idInput = row.querySelector('input[name="id"]');
                    const nameInput = row.querySelector('input[name="name"]');
                    const emailInput = row.querySelector('input[name="email"]');
                    const idError = checkId(idInput.value);
                    const nameError = checkName(nameInput.value);
                    const emailError = checkEmail(emailInput.value);
                    idInput.setCustomValidity(idError);
                    nameInput.setCustomValidity(nameError);
                    emailInput.setCustomValidity(emailError);
                    if (idError) {
                        return idInput;
                    }
                    if (nameError) {
                        return nameInput;
                    }
                    return emailError ? emailInput : null;
                }
                form.noValidate = true;
                form.addEventListener('input', (event) => {
                    if (event.target && event.target.setCustomValidity) {
                        event.target.setCustomValidity('');
                    }
                });
                form.addEventListener('submit', (event) => {
                    refresh(true);
                    let firstInvalid = null;
                    for (const row of rows.children) {
                        const invalid = validateRow(row);
                        if (!firstInvalid && invalid) {
                            firstInvalid = invalid;
                        }
                    }
                    if (firstInvalid) {
                        event.preventDefault();
                        firstInvalid.reportValidity();
                    }
                });
                refresh(true);
            })();

            // Панель тестов (dev-режим): опрос /tests/status и отрисовка результатов.
            (function () {
                const list = document.getElementById('tests-list');
                const summary = document.getElementById('tests-summary');
                const progress = document.getElementById('tests-progress');
                const progressBar = document.getElementById('tests-progress-bar');
                const hint = document.getElementById('tests-state-hint');
                const runButton = document.getElementById('tests-run-button');
                const globalError = document.getElementById('tests-global-error');
                if (!list || !summary || !progress || !progressBar || !hint || !runButton || !globalError) {
                    return;
                }
                const STATUS_SYMBOLS = { PENDING: '•', RUNNING: '…', PASSED: '✓', FAILED: '✕', SKIPPED: '—' };
                const STATUS_LABELS = {
                    PENDING: 'Ожидает',
                    RUNNING: 'Выполняется',
                    PASSED: 'Пройден',
                    FAILED: 'Провален',
                    SKIPPED: 'Пропущен'
                };
                const userOpen = new Map();
                let pollTimer = null;
                let lastPayload = '';

                function make(tag, className, text) {
                    const node = document.createElement(tag);
                    if (className) {
                        node.className = className;
                    }
                    if (text !== undefined && text !== null) {
                        node.textContent = text;
                    }
                    return node;
                }

                function formatDuration(ms) {
                    if (typeof ms !== 'number' || ms <= 0) {
                        return '';
                    }
                    if (ms < 1000) {
                        return ms + ' мс';
                    }
                    return (ms / 1000).toFixed(1).replace('.', ',') + ' с';
                }

                function renderSummary(data) {
                    summary.replaceChildren();
                    const stats = [
                        ['Всего', data.total, 'total'],
                        ['Успешно', data.passed, 'passed'],
                        ['Провалено', data.failed, 'failed'],
                        ['Пропущено', data.skipped, 'skipped']
                    ];
                    for (const stat of stats) {
                        const box = make('div', 'tests-stat tests-stat-' + stat[2]);
                        box.append(
                            make('div', 'tests-stat-value', String(stat[1])),
                            make('div', 'tests-stat-label', stat[0])
                        );
                        summary.append(box);
                    }
                    summary.hidden = false;
                }

                function renderClasses(data) {
                    list.replaceChildren();
                    if (!data.classes || data.classes.length === 0) {
                        let text = 'Список тестов появится после запуска.';
                        if (data.state === 'RUNNING') {
                            text = 'Поиск тестов…';
                        } else if (data.state === 'FINISHED') {
                            text = 'Тесты не найдены — проверьте, что TestDashboardMain запущен с тестовым classpath.';
                        }
                        list.append(make('p', 'hint', text));
                        return;
                    }
                    for (const cls of data.classes) {
                        const tests = cls.tests || [];
                        let passedCount = 0;
                        let failedCount = 0;
                        let skippedCount = 0;
                        for (const test of tests) {
                            if (test.status === 'PASSED') {
                                passedCount++;
                            } else if (test.status === 'FAILED') {
                                failedCount++;
                            } else if (test.status === 'SKIPPED') {
                                skippedCount++;
                            }
                        }
                        const details = document.createElement('details');
                        details.className = 'test-class';
                        details.open = userOpen.has(cls.className)
                            ? userOpen.get(cls.className)
                            : failedCount > 0;
                        details.addEventListener('toggle', () => {
                            userOpen.set(cls.className, details.open);
                        });

                        const head = document.createElement('summary');
                        head.className = 'test-class-head';
                        const title = make('span', 'test-class-title', cls.displayName || cls.className);
                        title.title = cls.className || '';
                        const meta = make('span', 'test-class-meta');
                        meta.append(make('span', '', 'Пройдено ' + passedCount + ' из ' + tests.length));
                        if (failedCount > 0) {
                            meta.append(make('span', 'test-badge test-failed', 'Провалено: ' + failedCount));
                        } else if (skippedCount > 0) {
                            meta.append(make('span', 'test-badge test-skipped', 'Пропущено: ' + skippedCount));
                        }
                        head.append(title, meta);
                        details.append(head);

                        const body = make('div', 'test-class-body');
                        for (const test of tests) {
                            const status = test.status || 'PENDING';
                            const item = make('div', 'test-item');
                            const row = make('div', 'test-row');
                            const badge = make(
                                'span',
                                'test-badge test-' + status.toLowerCase(),
                                (STATUS_SYMBOLS[status] || '') + ' ' + (STATUS_LABELS[status] || status)
                            );
                            const name = make('span', 'test-name', test.displayName || test.name || '');
                            const duration = make('span', 'test-duration', formatDuration(test.durationMs));
                            row.append(badge, name, duration);
                            item.append(row);
                            if (test.message) {
                                const errorBox = document.createElement('details');
                                errorBox.className = 'test-error';
                                const caption = make('summary', '', status === 'FAILED' ? 'Ошибка' : 'Подробности');
                                const pre = make('pre', '', test.message);
                                errorBox.append(caption, pre);
                                item.append(errorBox);
                            }
                            body.append(item);
                        }
                        details.append(body);
                        list.append(details);
                    }
                }

                function render(data) {
                    const state = data.state || 'NEVER_RUN';
                    const done = (data.passed || 0) + (data.failed || 0) + (data.skipped || 0);
                    globalError.hidden = true;
                    globalError.textContent = '';
                    if (data.error) {
                        globalError.hidden = false;
                        globalError.textContent = data.error;
                    }
                    if (state === 'RUNNING') {
                        const total = data.total || 0;
                        const percent = total > 0 ? Math.min(100, Math.round(done * 100 / total)) : 0;
                        progress.hidden = false;
                        progressBar.style.width = percent + '%';
                        progress.setAttribute('aria-valuenow', String(percent));
                        hint.textContent = total > 0
                            ? 'Выполняется: ' + done + ' из ' + total + ' тестов.'
                            : 'Подготовка списка тестов…';
                        runButton.disabled = true;
                        runButton.textContent = 'Идёт выполнение…';
                        renderSummary(data);
                    } else if (state === 'FINISHED') {
                        progress.hidden = true;
                        progressBar.style.width = '0%';
                        progress.setAttribute('aria-valuenow', '0');
                        runButton.disabled = false;
                        runButton.textContent = 'Запустить все тесты';
                        let text = 'Прогон завершён: пройдено ' + (data.passed || 0)
                            + ' из ' + (data.total || 0);
                        if (data.failed > 0) {
                            text += ', провалено ' + data.failed;
                        }
                        if (data.skipped > 0) {
                            text += ', пропущено ' + data.skipped;
                        }
                        hint.textContent = (data.total || 0) > 0 ? text + '.' : 'Тесты не найдены.';
                        renderSummary(data);
                    } else {
                        progress.hidden = true;
                        progressBar.style.width = '0%';
                        progress.setAttribute('aria-valuenow', '0');
                        runButton.disabled = false;
                        runButton.textContent = 'Запустить все тесты';
                        hint.textContent = 'Тесты ещё не запускались — нажмите кнопку.';
                        summary.replaceChildren();
                        summary.hidden = true;
                    }
                    renderClasses(data);
                }

                async function loadStatus() {
                    pollTimer = null;
                    try {
                        const response = await fetch('/tests/status', { cache: 'no-store' });
                        if (!response.ok) {
                            throw new Error('HTTP ' + response.status);
                        }
                        const data = await response.json();
                        const serialized = JSON.stringify(data);
                        if (serialized !== lastPayload) {
                            lastPayload = serialized;
                            render(data);
                        }
                        if (data.state === 'RUNNING') {
                            pollTimer = setTimeout(loadStatus, 500);
                        }
                    } catch (error) {
                        globalError.hidden = false;
                        globalError.textContent = 'Не удалось получить состояние тестов: '
                            + (error && error.message ? error.message : String(error));
                        pollTimer = setTimeout(loadStatus, 2000);
                    }
                }

                loadStatus();
            })();
        """;
}
