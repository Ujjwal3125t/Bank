import java.util.*;

/**
 * JsonHelper.java
 * ================
 * Lightweight JSON utility for parsing and building JSON strings.
 * Uses NO external libraries — pure Java implementation.
 * 
 * OOP Concepts: Encapsulation, Static utility methods
 */
public class JsonHelper {

    /**
     * Parses a simple flat JSON object string into a Map.
     * Handles: strings, numbers, booleans.
     * Example: {"name":"John","age":25} -> Map{name=John, age=25}
     */
    public static Map<String, String> parseJson(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null || json.trim().isEmpty()) return map;

        // Remove outer braces and whitespace
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);

        // Split by comma, but respect quoted strings
        List<String> pairs = splitJsonPairs(json);

        for (String pair : pairs) {
            int colonIdx = pair.indexOf(':');
            if (colonIdx == -1) continue;

            String key = pair.substring(0, colonIdx).trim();
            String value = pair.substring(colonIdx + 1).trim();

            // Remove quotes from key
            key = removeQuotes(key);
            // Remove quotes from value
            value = removeQuotes(value);

            map.put(key, value);
        }

        return map;
    }

    /**
     * Splits JSON pairs by commas, respecting quoted strings.
     */
    private static List<String> splitJsonPairs(String json) {
        List<String> pairs = new ArrayList<>();
        int depth = 0;
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }

            if (!inQuotes) {
                if (c == '{' || c == '[') depth++;
                if (c == '}' || c == ']') depth--;
                if (c == ',' && depth == 0) {
                    pairs.add(current.toString());
                    current = new StringBuilder();
                    continue;
                }
            }

            current.append(c);
        }

        if (current.length() > 0) {
            pairs.add(current.toString());
        }

        return pairs;
    }

    /**
     * Removes surrounding quotes from a string.
     */
    private static String removeQuotes(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    /**
     * Escapes a string for JSON output.
     */
    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // ──────────────────────────────────────────────
    //  JSON Builder — Fluent API for building JSON
    // ──────────────────────────────────────────────
    public static class JsonBuilder {
        private final StringBuilder sb = new StringBuilder();
        private boolean first = true;

        public JsonBuilder() {
            sb.append("{");
        }

        public JsonBuilder put(String key, String value) {
            addComma();
            sb.append("\"").append(escapeJson(key)).append("\":\"").append(escapeJson(value)).append("\"");
            return this;
        }

        public JsonBuilder put(String key, double value) {
            addComma();
            sb.append("\"").append(escapeJson(key)).append("\":").append(String.format("%.2f", value));
            return this;
        }

        public JsonBuilder put(String key, int value) {
            addComma();
            sb.append("\"").append(escapeJson(key)).append("\":").append(value);
            return this;
        }

        public JsonBuilder put(String key, boolean value) {
            addComma();
            sb.append("\"").append(escapeJson(key)).append("\":").append(value);
            return this;
        }

        public JsonBuilder putRaw(String key, String rawJson) {
            addComma();
            sb.append("\"").append(escapeJson(key)).append("\":").append(rawJson);
            return this;
        }

        private void addComma() {
            if (!first) sb.append(",");
            first = false;
        }

        public String build() {
            sb.append("}");
            return sb.toString();
        }
    }

    /**
     * Converts a list of JSON strings into a JSON array string.
     */
    public static String toJsonArray(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(items.get(i));
        }
        sb.append("]");
        return sb.toString();
    }
}
