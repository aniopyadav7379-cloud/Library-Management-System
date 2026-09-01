import java.util.*;

/**
 * Tiny dependency-free JSON helpers. Only supports what this project needs:
 * writing objects/arrays of strings, numbers and booleans, and parsing a
 * flat JSON object (string/number/boolean values, no nesting) sent from
 * the browser in POST/PUT request bodies.
 */
public final class Json {

    private Json() {}

    // ---------------------------------------------------------------
    // Writing
    // ---------------------------------------------------------------

    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    public static String str(String s) {
        return "\"" + escape(s) + "\"";
    }

    /** Builds a flat JSON object from ordered key/value pairs. Values are inserted as-is (already-quoted JSON). */
    public static class ObjectBuilder {
        private final StringBuilder sb = new StringBuilder("{");
        private boolean first = true;

        public ObjectBuilder put(String key, String rawJsonValue) {
            if (!first) sb.append(',');
            first = false;
            sb.append(str(key)).append(':').append(rawJsonValue);
            return this;
        }

        public ObjectBuilder putStr(String key, String value) { return put(key, str(value)); }
        public ObjectBuilder putNum(String key, long value) { return put(key, String.valueOf(value)); }
        public ObjectBuilder putBool(String key, boolean value) { return put(key, String.valueOf(value)); }
        public ObjectBuilder putNullable(String key, String value) {
            return put(key, value == null ? "null" : str(value));
        }

        public String build() { return sb.append('}').toString(); }
    }

    public static String array(List<String> jsonObjects) {
        return "[" + String.join(",", jsonObjects) + "]";
    }

    public static String error(String message) {
        return new ObjectBuilder().putStr("error", message).build();
    }

    // ---------------------------------------------------------------
    // Parsing (flat objects only: {"key":"value","n":1,"b":true})
    // ---------------------------------------------------------------

    public static Map<String, String> parseFlatObject(String body) {
        Map<String, String> result = new LinkedHashMap<>();
        if (body == null) return result;
        String s = body.trim();
        if (s.isEmpty()) return result;
        if (s.startsWith("{")) s = s.substring(1);
        if (s.endsWith("}")) s = s.substring(0, s.length() - 1);

        int i = 0;
        int n = s.length();
        while (i < n) {
            while (i < n && (s.charAt(i) == ',' || Character.isWhitespace(s.charAt(i)))) i++;
            if (i >= n) break;
            if (s.charAt(i) != '"') break;
            int[] keyEnd = new int[1];
            String key = parseJsonString(s, i, keyEnd);
            i = keyEnd[0];
            while (i < n && (s.charAt(i) == ':' || Character.isWhitespace(s.charAt(i)))) i++;
            if (i >= n) break;

            String value;
            if (s.charAt(i) == '"') {
                int[] valEnd = new int[1];
                value = parseJsonString(s, i, valEnd);
                i = valEnd[0];
            } else {
                int start = i;
                while (i < n && s.charAt(i) != ',' && s.charAt(i) != '}') i++;
                value = s.substring(start, i).trim();
                if (value.equals("null")) value = null;
            }
            result.put(key, value);
        }
        return result;
    }

    private static String parseJsonString(String s, int start, int[] endOut) {
        // s.charAt(start) == '"'
        StringBuilder sb = new StringBuilder();
        int i = start + 1;
        while (i < s.length() && s.charAt(i) != '"') {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                switch (next) {
                    case 'n' -> sb.append('\n');
                    case 't' -> sb.append('\t');
                    case 'r' -> sb.append('\r');
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    default -> sb.append(next);
                }
                i += 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        endOut[0] = i + 1;
        return sb.toString();
    }
}
