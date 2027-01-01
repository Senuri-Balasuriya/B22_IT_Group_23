package group23.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads config.properties. A -D option on the command line wins over the file. */
public final class ConfigReader {
    private static final Properties FILE = load();

    private ConfigReader() {}

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (in == null) throw new IllegalStateException("config.properties not found");
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
        return p;
    }

    public static String get(String key) {
        String value = System.getProperty(key, FILE.getProperty(key));
        if (value == null) throw new IllegalStateException("Missing setting: " + key);
        return value;
    }
}
