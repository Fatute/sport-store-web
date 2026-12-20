package sportshop.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.temporal.TemporalAccessor;

public final class JsonUtil {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeHierarchyAdapter(TemporalAccessor.class,
                    (JsonSerializer<TemporalAccessor>) (value, type, context) -> new JsonPrimitive(value.toString()))
            .create();

    private JsonUtil() {}

    public static String toJson(Object value) {
        return GSON.toJson(value);
    }
}
