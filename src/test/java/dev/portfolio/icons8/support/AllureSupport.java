package dev.portfolio.icons8.support;

import dev.portfolio.icons8.config.TestConfig;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class AllureSupport {
    private AllureSupport() { }

    public static void attach(String name, String type, byte[] bytes, String extension) {
        Allure.addAttachment(name, type, new ByteArrayInputStream(bytes), extension);
    }

    public static void writeEnvironment() throws IOException {
        Path directory = Path.of(System.getProperty("allure.results.directory", "build/allure-results"));
        Files.createDirectories(directory);
        Properties properties = new Properties();
        properties.setProperty("Browser", "Chromium");
        properties.setProperty("Base URL", TestConfig.baseUrl());
        properties.setProperty("REST API", TestConfig.apiBaseUrl());
        properties.setProperty("Authentication", "Anonymous; no API keys");
        properties.setProperty("Java", System.getProperty("java.version"));
        properties.setProperty("OS", System.getProperty("os.name"));
        try (var stream = Files.newOutputStream(directory.resolve("environment.properties"))) {
            properties.store(stream, "Icons8 test run");
        }
        try (var stream = AllureSupport.class.getResourceAsStream("/categories.json")) {
            if (stream != null) Files.copy(stream, directory.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
