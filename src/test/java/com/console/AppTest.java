package com.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the App class
 */
@DisplayName("App Tests")
class AppTest {

    private App app;

    @BeforeEach
    void setUp() {
        app = new App();
    }

    @Test
    @DisplayName("Test App initialization")
    void testAppInitialization() {
        assertNotNull(app, "App instance should be created successfully");
    }

    @Test
    @DisplayName("Test server port constant")
    void testServerPortConstant() {
        int port = App.getServerPort();
        assertEquals(8888, port, "Server port should be 8888");
    }

    @Test
    @DisplayName("Test server port is valid range")
    void testServerPortValidRange() {
        int port = App.getServerPort();
        assertTrue(port > 0 && port <= 65535, "Port should be within valid range (1-65535)");
    }

    @Test
    @DisplayName("Test executor service can be set")
    void testExecutorServiceCanBeSet() {
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        assertDoesNotThrow(() -> App.setExecutorService(executorService));
        executorService.shutdown();
    }

    @Test
    @DisplayName("Test port is not a reserved system port")
    void testPortNotReserved() {
        int port = App.getServerPort();
        assertTrue(port > 1024, "Port should be above reserved port range (1024)");
    }
}