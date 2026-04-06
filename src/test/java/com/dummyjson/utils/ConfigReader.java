package com.dummyjson.utils;

import java.io.InputStream;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads configuration priority:
 * 
 *  1. Environment variables (CI mode - GitHub Secrets)
 *  2. config.{environment}.properties file (for local development)
 * 
 * How to set active environment? By set it via -Denvironment=staging|production on Gradle command
 * If it's not specified, defaults to "staging"
 * 
 * Example ways to call environment variables & config properties
 *  On feature file: {ENV:BASE_URL}
 *  On java code: ConfigReader.get("base.url")
 *  On properties file: base.url=https://dummyjson.com
 */
public class ConfigReader {
    
    private static final Properties properties = new Properties();
    private static final String environment;
    private static final Pattern VAR_PATTERN = Pattern.compile("\\{ENV:([^}]+)}");

    static {
        // Resolve active environment from -Denvironment parameter (default: staging)
        environment = System.getProperty("environment", "staging");

        String filename = "config/config." + environment + ".properties";
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(filename)) {
            if (input != null) {
                properties.load(input);
                System.out.println("ConfigReader loaded using " + filename);
            } else {
                System.out.println("File " + filename + " not found, so ConfigReader loaded using environment variable on CI");
            }
        } catch (Exception e) {
            System.out.println("ConfigReader failed to load " + filename + " - " + e.getMessage());
        }
    }

    /**
     * Retrieves config value using this priority:
     * 
     *  1. Environment variable (e.g., BASE_URL)
     *  2. Properties file value (e.g., base.url)
     *  3. null if neither found
     */
    public static String get(String key) {
        String envVarName = toEnvVarName(key);
        String propsKey = toPropertiesKey(key);

        // 1. Try environment variable first (CI mode)
        String envValue = System.getenv(envVarName);
        if (envValue != null && !envValue.isEmpty()) {
            return envValue;
        }

        // 2. Fall back to properties file (local development mode)
        return properties.getProperty(propsKey);
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static String getEnvironment() {
        return environment;
    }

    public static String resolveVariable(String text) {
        if (text == null || !text.contains("{ENV:")) {
            return text;
        }

        Matcher matcher = VAR_PATTERN.matcher(text);
        StringBuilder resolved = new StringBuilder();

        while (matcher.find()) {
            String key = matcher.group(1);
            String value = get(key);

            if (value == null) {
                throw new IllegalStateException(
                    "Config key '" + key + "' not found."
                    + "Checked environment variable '" + toEnvVarName(key) + "' and "
                    + "'" + toPropertiesKey(key) + "' in config." + environment + ".properties. "
                );
            }
            matcher.appendReplacement(resolved, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(resolved);

        return resolved.toString();
    }

    private static String toEnvVarName(String key) {
        return key.replace(".", "_").toUpperCase();
    }

    private static String toPropertiesKey(String key) {
        return key.replace("_", ".").toLowerCase();
    }
}
