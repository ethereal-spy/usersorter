package ru.project.usersorter.web;

import java.util.List;

/**
 * Сериализует снимок {@link TestDashboard.Snapshot} в JSON без сторонних библиотек.
 */
final class TestDashboardJson {

    private TestDashboardJson() {
    }

    static String toJson(TestDashboard.Snapshot snapshot) {
        if (snapshot == null) {
            return "null";
        }
        StringBuilder out = new StringBuilder(16_384);
        out.append("{\"state\":").append(quote(snapshot.state() == null ? null : snapshot.state().name()))
                .append(",\"startedAt\":").append(snapshot.startedAtEpochMs())
                .append(",\"finishedAt\":").append(snapshot.finishedAtEpochMs())
                .append(",\"total\":").append(snapshot.total())
                .append(",\"passed\":").append(snapshot.passed())
                .append(",\"failed\":").append(snapshot.failed())
                .append(",\"skipped\":").append(snapshot.skipped())
                .append(",\"error\":").append(quote(snapshot.error()))
                .append(",\"classes\":[");
        List<TestDashboard.TestClass> classes = snapshot.classes();
        for (int i = 0; i < classes.size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            TestDashboard.TestClass testClass = classes.get(i);
            out.append("{\"className\":").append(quote(testClass.className()))
                    .append(",\"displayName\":").append(quote(testClass.displayName()))
                    .append(",\"tests\":[");
            List<TestDashboard.TestCase> tests = testClass.tests();
            for (int j = 0; j < tests.size(); j++) {
                if (j > 0) {
                    out.append(',');
                }
                TestDashboard.TestCase test = tests.get(j);
                out.append("{\"id\":").append(quote(test.id()))
                        .append(",\"name\":").append(quote(test.name()))
                        .append(",\"displayName\":").append(quote(test.displayName()))
                        .append(",\"status\":").append(quote(test.status() == null ? null : test.status().name()))
                        .append(",\"durationMs\":").append(Math.max(0L, test.durationMs()))
                        .append(",\"message\":").append(quote(test.message()))
                        .append('}');
            }
            out.append("]}");
        }
        out.append("]}");
        return out.toString();
    }

    static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder out = new StringBuilder(value.length() + 2);
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        appendUnicodeEscape(out, c);
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
        return out.toString();
    }

    private static void appendUnicodeEscape(StringBuilder out, char c) {
        String hex = Integer.toHexString(c);
        out.append("\\u");
        for (int i = hex.length(); i < 4; i++) {
            out.append('0');
        }
        out.append(hex);
    }
}
