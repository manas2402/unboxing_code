package com.manas.flipkart.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads config.properties once. Any key can be overridden with -Dkey=value. */
public final class ConfigReader {

    private static final Properties PROPS = load();

    private ConfigReader() {
    }

    private static Properties load() {
        try (InputStream in = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            Properties props = new Properties();
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read config.properties", e);
        }
    }

    public static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key, "")).trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
