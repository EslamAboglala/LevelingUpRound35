package automatesttasks.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import org.openqa.selenium.json.Json;

/**
 * Loads test configuration variables once from {@code test-variables.json} on the test classpath.
 */
public final class TestConfig {
    private static final String VARIABLES_FILE = "test-variables.json";
    private static final Map<String, Object> VARIABLES = loadVariables();

    private TestConfig() {
    }

    public static String get(String key) {
        return getOptional(key).orElseThrow(() ->
                new IllegalStateException("Missing or blank variable in " + VARIABLES_FILE + ": " + key));
    }

    public static Optional<String> getOptional(String key) {
        Object value = VARIABLES.get(key);
        if (value instanceof String text && !text.isBlank()) {
            return Optional.of(text.trim());
        }
        return Optional.empty();
    }

    private static Map<String, Object> loadVariables() {
        try (InputStream stream = TestConfig.class.getClassLoader().getResourceAsStream(VARIABLES_FILE)) {
            if (stream == null) {
                throw new IllegalStateException("Test variables file not found: " + VARIABLES_FILE);
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Map<String, Object> parsed = new Json().toType(reader, Json.MAP_TYPE);
                if (parsed == null) {
                    throw new IllegalStateException("Test variables file is empty: " + VARIABLES_FILE);
                }
                return Map.copyOf(parsed);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load test variables file: " + VARIABLES_FILE, exception);
        }
    }
}
