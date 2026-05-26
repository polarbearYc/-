package middleware.common;

import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonUtil {
    private JsonUtil() {
    }

    public static String toJson(Message message) {
        StringBuilder builder = new StringBuilder();
        builder.append('{');
        appendField(builder, "type", message.getType());
        builder.append(',');
        appendField(builder, "topic", message.getTopic());
        builder.append(',');
        appendField(builder, "payload", message.getPayload());
        builder.append(',');
        builder.append("\"timestamp\":").append(message.getTimestamp());
        builder.append('}');
        return builder.toString();
    }

    public static Message fromJson(String json) {
        Map<String, String> fields = parseObject(json);
        return new Message(
                fields.getOrDefault("type", ""),
                fields.getOrDefault("topic", ""),
                fields.getOrDefault("payload", ""),
                Long.parseLong(fields.getOrDefault("timestamp", "0"))
        );
    }

    public static String object(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("keyValues must contain pairs");
        }
        StringBuilder builder = new StringBuilder();
        builder.append('{');
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i > 0) {
                builder.append(',');
            }
            appendField(builder, keyValues[i], keyValues[i + 1]);
        }
        builder.append('}');
        return builder.toString();
    }

    private static void appendField(StringBuilder builder, String key, String value) {
        builder.append('"').append(escape(key)).append("\":");
        builder.append('"').append(escape(value == null ? "" : value)).append('"');
    }

    private static Map<String, String> parseObject(String json) {
        Map<String, String> result = new LinkedHashMap<>();
        int index = skipWhitespace(json, 0);
        if (json.charAt(index) != '{') {
            throw new IllegalArgumentException("JSON object must start with {");
        }
        index++;
        while (index < json.length()) {
            index = skipWhitespace(json, index);
            if (json.charAt(index) == '}') {
                return result;
            }
            ParsedString key = readString(json, index);
            index = skipWhitespace(json, key.nextIndex);
            if (json.charAt(index) != ':') {
                throw new IllegalArgumentException("Expected ':' after key");
            }
            index = skipWhitespace(json, index + 1);
            String value;
            if (json.charAt(index) == '"') {
                ParsedString parsedValue = readString(json, index);
                value = parsedValue.value;
                index = parsedValue.nextIndex;
            } else {
                int start = index;
                while (index < json.length() && json.charAt(index) != ',' && json.charAt(index) != '}') {
                    index++;
                }
                value = json.substring(start, index).trim();
            }
            result.put(key.value, value);
            index = skipWhitespace(json, index);
            if (json.charAt(index) == ',') {
                index++;
            }
        }
        throw new IllegalArgumentException("JSON object not closed");
    }

    private static ParsedString readString(String json, int index) {
        if (json.charAt(index) != '"') {
            throw new IllegalArgumentException("Expected string at index " + index);
        }
        StringBuilder builder = new StringBuilder();
        index++;
        while (index < json.length()) {
            char current = json.charAt(index++);
            if (current == '"') {
                return new ParsedString(builder.toString(), index);
            }
            if (current == '\\') {
                char escaped = json.charAt(index++);
                switch (escaped) {
                    case '"':
                    case '\\':
                    case '/':
                        builder.append(escaped);
                        break;
                    case 'b':
                        builder.append('\b');
                        break;
                    case 'f':
                        builder.append('\f');
                        break;
                    case 'n':
                        builder.append('\n');
                        break;
                    case 'r':
                        builder.append('\r');
                        break;
                    case 't':
                        builder.append('\t');
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported escape: \\" + escaped);
                }
            } else {
                builder.append(current);
            }
        }
        throw new IllegalArgumentException("String not closed");
    }

    private static int skipWhitespace(String text, int index) {
        while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
            index++;
        }
        return index;
    }

    private static String escape(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            switch (current) {
                case '"':
                    builder.append("\\\"");
                    break;
                case '\\':
                    builder.append("\\\\");
                    break;
                case '\b':
                    builder.append("\\b");
                    break;
                case '\f':
                    builder.append("\\f");
                    break;
                case '\n':
                    builder.append("\\n");
                    break;
                case '\r':
                    builder.append("\\r");
                    break;
                case '\t':
                    builder.append("\\t");
                    break;
                default:
                    builder.append(current);
                    break;
            }
        }
        return builder.toString();
    }

    private static class ParsedString {
        private final String value;
        private final int nextIndex;

        private ParsedString(String value, int nextIndex) {
            this.value = value;
            this.nextIndex = nextIndex;
        }
    }
}
