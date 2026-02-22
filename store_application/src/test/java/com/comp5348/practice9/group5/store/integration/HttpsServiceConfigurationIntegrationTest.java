package com.comp5348.practice9.group5.store.integration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpsServiceConfigurationIntegrationTest {

    @ParameterizedTest
    @CsvSource({
            "store_application,8080",
            "bank_application,8081",
            "delivery_application,8082",
            "email_application,8083"
    })
    void eachServiceShouldDeclareHttpsServerConfiguration(String moduleName, String expectedPort) throws IOException {
        Path applicationProperties = Path.of("..", moduleName, "src", "main", "resources", "application.properties").normalize();
        assertTrue(Files.exists(applicationProperties), "Missing configuration file: " + applicationProperties);

        Properties properties = new Properties();
        properties.load(Files.newBufferedReader(applicationProperties));

        assertEquals(expectedPort, properties.getProperty("server.port"));
        assertNotNull(properties.getProperty("server.ssl.key-store"));
        assertNotNull(properties.getProperty("server.ssl.key-store-password"));
        assertNotNull(properties.getProperty("server.ssl.key-store-type"));
        assertNotNull(properties.getProperty("server.ssl.key-alias"));
        assertTrue(properties.getProperty("server.ssl.key-store").startsWith("classpath:"));
    }

    @ParameterizedTest
    @CsvSource({
            "store_application",
            "bank_application",
            "delivery_application",
            "email_application"
    })
    void eachServiceShouldKeepActuatorDependencyForHealthEndpoint(String moduleName) throws IOException {
        Path buildFile = Path.of("..", moduleName, "build.gradle").normalize();
        assertTrue(Files.exists(buildFile), "Missing build file: " + buildFile);

        String buildGradle = Files.readString(buildFile);
        assertTrue(buildGradle.contains("spring-boot-starter-actuator"));
    }
}
