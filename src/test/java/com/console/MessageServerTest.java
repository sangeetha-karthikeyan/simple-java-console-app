package com.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the MessageServer class
 */
@DisplayName("MessageServer Tests")
class MessageServerTest {

    private MessageServer server;
    private static final int TEST_PORT = 9999;

    @BeforeEach
    void setUp() throws IOException {
        server = new MessageServer(TEST_PORT);
    }

    @Test
    @DisplayName("Test server instantiation")
    void testServerInstantiation() {
        assertNotNull(server, "Server instance should be created");
        assertEquals(TEST_PORT, server.getPort(), "Server port should match");
    }

    @Test
    @DisplayName("Test server port getter")
    void testServerPortGetter() {
        int port = server.getPort();
        assertEquals(TEST_PORT, port, "getPort() should return the configured port");
    }

    @Test
    @DisplayName("Test server is not running initially")
    void testServerNotRunningInitially() {
        assertFalse(server.isRunning(), "Server should not be running initially");
    }

    @Test
    @DisplayName("Test server can be shutdown without error")
    void testServerShutdown() {
        assertDoesNotThrow(() -> server.shutdown(), "Server shutdown should not throw exception");
        assertFalse(server.isRunning(), "Server should not be running after shutdown");
    }

    @Test
    @DisplayName("Test multiple servers on different ports")
    void testMultipleServersOnDifferentPorts() throws IOException {
        MessageServer server1 = new MessageServer(9998);
        MessageServer server2 = new MessageServer(9997);
        
        assertEquals(9998, server1.getPort());
        assertEquals(9997, server2.getPort());
        assertNotEquals(server1.getPort(), server2.getPort());
        
        server1.shutdown();
        server2.shutdown();
    }

    @Test
    @DisplayName("Test server can handle shutdown when not started")
    void testServerShutdownWhenNotStarted() {
        assertFalse(server.isRunning(), "Server should not be running");
        assertDoesNotThrow(() -> server.shutdown(), "Shutdown of non-running server should not throw");
    }
}