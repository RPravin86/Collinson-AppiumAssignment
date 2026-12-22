package com.activityranking.config;

import com.activityranking.enums.Platform;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class ConfigManager {

    private final Properties properties = new Properties();
    private final String platformPrefix;

    public ConfigManager() {
        this(null);
    }

    // Platform defaults: Load shared settings before platform overrides.
    public ConfigManager(Platform platform) {
        load("config/config.properties");

        if (platform == null) {
            platformPrefix = "";
        } else {
            String name = platform.name().toLowerCase(Locale.ROOT);
            platformPrefix = name + ".";
            load("config/" + name + ".properties");
        }
    }

    // Property precedence: Prefer platform JVM overrides, global JVM overrides, then file values.
    public String get(String key) {
        String value = platformPrefix.isEmpty()
                ? null : System.getProperty(platformPrefix + key);

        if (value == null) {
            value = System.getProperty(key, properties.getProperty(key));
        }

        if (value == null) {
            throw new IllegalArgumentException("Missing configuration: " + key);
        }

        return value.trim();
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    private void load(String path) {
        try (InputStream input = ConfigManager.class.getClassLoader()
                .getResourceAsStream(path)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found: " + path);
            }

            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load configuration: " + path, e);
        }
    }
}
