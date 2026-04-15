package com.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;

import java.io.*;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the MessageClient class
 */
@DisplayName("MessageClient Tests")
class MessageClientTest {

    private static final String TEST_HOST = "localhost";
    private static final int TEST_PORT = 9996;
    private MessageClient client;

    @BeforeEach
    void setUp() throws IOException {
        client = new MessageClient(TEST_HOST, TEST_PORT);
    }

    @Test
    @DisplayName("Test client instantiation")
    void testClientInstantiation() {
        assertNotNull(client, "Client instance should be created");
    }

    @Test
    @DisplayName("Test client host getter")
    void testClientHostGetter() {
        assertEquals(TEST_HOST, client.getHost(), "Client host should match");
    }

    @Test
    @DisplayName("Test client port getter")
    void testClientPortGetter() {
        assertEquals(TEST_PORT, client.getPort(), "Client port should match");
    }

    @Test
    @DisplayName("Test client is not connected initially")
    void testClientNotConnectedInitially() {
        assertFalse(client.isConnected(), "Client should not be connected initially");
    }

    @Test
    @DisplayName("Test connection fails when server is not running")
    void testConnectionFailsWhenServerNotRunning() {
        boolean connected = client.connect();
        assertFalse(connected, "Connection should fail when server is not running");
    }

    @Test
    @DisplayName("Test client disconnect without connection")
    void testClientDisconnectWithoutConnection() {
        assertDoesNotThrow(() -> client.disconnect(), "Disconnect without connection should not throw");
        assertFalse(client.isConnected(), "Client should not be connected after disconnect");
    }

    @Test
    @DisplayName("Test send message throws exception when not connected")
    void testSendMessageNotConnected() {
        assertThrows(IOException.class, () -> client.sendMessage("test"), 
                "Sending message without connection should throw IOException");
    }

    @Test
    @DisplayName("Test send empty message throws exception")
    void testSendEmptyMessageThrows() throws IOException {
        // Create a mock server temporarily
        ServerSocket tempServer = new ServerSocket(TEST_PORT);
        new Thread(() -> {
            try {
                tempServer.accept();
            } catch (IOException e) {
                // Expected
            }
        }).start();

        client.connect();
        
        if (client.isConnected()) {
            assertThrows(IOException.class, () -> client.sendMessage(""), 
                    "Sending empty message should throw IOException");
            client.disconnect();
        }
        
        tempServer.close();
    }

    @Test
    @DisplayName("Test client properties are correctly set")
    void testClientProperties() {
        assertEquals(TEST_HOST, client.getHost(), "Host should be localhost");
        assertEquals(TEST_PORT, client.getPort(), "Port should be " + TEST_PORT);
        assertFalse(client.isConnected(), "Should not be connected initially");
    }
}