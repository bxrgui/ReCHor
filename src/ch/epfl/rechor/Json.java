package ch.epfl.rechor;

import java.util.List;
import java.util.Map;

public sealed interface Json {

    public record JArray(List<Json> list) implements Json{
        @Override
        public final String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append('[');
            boolean first = true;
            for (Json json : list) {
                if (!first) {
                    stringBuilder.append(',');
                }
                first = false;
                stringBuilder.append(json.toString());
            }
            stringBuilder.append(']');
            return stringBuilder.toString();
        }
    }
    
    record JObject(Map<String, Json> map) implements Json {
        @Override
        public final String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("{");
            boolean first = true;
            for (Map.Entry<String, Json> entry : map.entrySet()) {
                if (!first) {
                    stringBuilder.append(",");
                }
                first = false;
                stringBuilder.append('"').append(entry.getKey()).append('"')
                             .append(":")
                             .append(entry.getValue().toString());
            }
            stringBuilder.append("}");
            return stringBuilder.toString();
        }
    }

    record JString(String jsonString) implements Json {
        @Override
        public final String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append('"').append(jsonString).append('"');
            return stringBuilder.toString();
        }
    }

    record JNumber(Double jsonDouble) implements Json {
        @Override
        public final String toString() {
            return Double.toString(jsonDouble);
        }
    }
}
