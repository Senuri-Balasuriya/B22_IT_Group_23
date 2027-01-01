package group23.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads test data from data/<module>/<name>.properties. */
public final class TestData {
    private final Properties values = new Properties();

    public TestData(String path) {
        try (InputStream in = TestData.class.getResourceAsStream("/data/" + path)) {
            if (in == null) throw new IllegalStateException("Test data not found: " + path);
            values.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    public String text(String key) {
        String value = values.getProperty(key);
        if (value == null) throw new IllegalStateException("Missing test data: " + key);
        return value;
    }

    public double number(String key) {
        return Double.parseDouble(text(key));
    }
}
