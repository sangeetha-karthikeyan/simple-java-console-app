package com.console;

import java.io.*;
import java.net.*;

/**
 * TCP Message Client - Connects to a server and sends messages.
 * Receives responses from the server.
 */
public class MessageClient {

    private static final int CONNECTION_TIMEOUT = 5000; // 5 seconds
    private static final int SOCKET_TIMEOUT = 10000; // 10 seconds
    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private volatile boolean isConnected;

    /**
     * Constructor
     */
    public MessageClient(String host, int port) throws IOException {
        this.host = host;
        this.port = port;
        this.isConnected = false;
    }

    /**
     * Connect to the server
     */
    public boolean connect() {
        try {
            System.out.println("[CLIENT] Attempting to connect to " + host + ":" + port);
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), CONNECTION_TIMEOUT);
            socket.setSoTimeout(SOCKET_TIMEOUT);

            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

            isConnected = true;
            System.out.println("[CLIENT] Successfully connected to server at " + host + ":" + port);
            return true;

        } catch (SocketTimeoutException e) {
            System.err.println("[CLIENT] Connection timeout: Server not responding within " + CONNECTION_TIMEOUT + "ms");
            return false;
        } catch (ConnectException e) {
            System.err.println("[CLIENT] Connection refused: Server may not be running on " + host + ":" + port);
            return false;
        } catch (IOException e) {
            System.err.println("[CLIENT] Connection error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send a message to the server and receive response
     */
    public String sendMessage(String message) throws IOException {
        if (!isConnected || socket == null || socket.isClosed()) {
            throw new IOException("Client is not connected to server");
        }

        if (message == null || message.isEmpty()) {
            throw new IOException("Message cannot be empty");
        }

        try {
            System.out.println("[CLIENT] Sending message: " + message);
            output.println(message);

            String response = input.readLine();
            if (response == null) {
                throw new IOException("Server closed connection");
            }

            return response;

        } catch (SocketTimeoutException e) {
            throw new IOException("No response from server (timeout)", e);
        } catch (IOException e) {
            isConnected = false;
            throw new IOException("Error communicating with server: " + e.getMessage(), e);
        }
    }

    /**
     * Disconnect from the server
     */
    public void disconnect() {
        isConnected = false;
        try {
            if (output != null) {
                output.close();
            }
            if (input != null) {
                input.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("[CLIENT] Disconnected from server");
        } catch (IOException e) {
            System.err.println("[CLIENT] Error during disconnection: " + e.getMessage());
        }
    }

    /**
     * Check if client is connected
     */
    public boolean isConnected() {
        return isConnected && socket != null && socket.isConnected() && !socket.isClosed();
    }

    /**
     * Get host
     */
    public String getHost() {
        return host;
    }

    /**
     * Get port
     */
    public int getPort() {
        return port;
    }
}