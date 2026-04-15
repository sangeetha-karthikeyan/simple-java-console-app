package com.console;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * TCP Message Server - Listens on a port and handles client connections.
 * Receives messages from clients and sends responses back.
 */
public class MessageServer {

    private static final int THREAD_POOL_SIZE = 10;
    private static final int SOCKET_TIMEOUT = 30000; // 30 seconds
    private final int port;
    private ServerSocket serverSocket;
    private ExecutorService executorService;
    private volatile boolean isRunning;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Constructor
     */
    public MessageServer(int port) throws IOException {
        this.port = port;
        this.executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        this.isRunning = false;
    }

    /**
     * Start the server and listen for client connections
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        isRunning = true;
        System.out.println("[SERVER] Server started on port " + port);
        System.out.println("[SERVER] Listening for client connections...\n");

        try {
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[SERVER] New client connected: " + clientSocket.getInetAddress().getHostAddress());
                executorService.submit(new ClientHandler(clientSocket));
            }
        } catch (SocketException e) {
            if (isRunning) {
                System.err.println("[SERVER] Server socket error: " + e.getMessage());
            }
        } finally {
            shutdown();
        }
    }

    /**
     * Shutdown the server gracefully
     */
    public void shutdown() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Error closing server socket: " + e.getMessage());
        }
        
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
        System.out.println("[SERVER] Server shutdown complete");
    }

    /**
     * Check if server is running
     */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Get server port
     */
    public int getPort() {
        return port;
    }

    /**
     * Inner class to handle individual client connections
     */
    private static class ClientHandler implements Runnable {
        private final Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                socket.setSoTimeout(SOCKET_TIMEOUT);
                
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

                String messageFromClient;
                while ((messageFromClient = input.readLine()) != null) {
                    String timestamp = LocalDateTime.now().format(formatter);
                    System.out.println("[SERVER] [" + timestamp + "] Received from " + 
                            socket.getInetAddress().getHostAddress() + ": " + messageFromClient);

                    // Process message and generate response
                    String response = processMessage(messageFromClient);
                    output.println(response);
                    System.out.println("[SERVER] [" + timestamp + "] Response sent: " + response + "\n");
                }
            } catch (SocketTimeoutException e) {
                System.err.println("[SERVER] Client connection timeout");
            } catch (IOException e) {
                System.err.println("[SERVER] Client communication error: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                    System.out.println("[SERVER] Client disconnected: " + socket.getInetAddress().getHostAddress());
                } catch (IOException e) {
                    System.err.println("[SERVER] Error closing client socket: " + e.getMessage());
                }
            }
        }

        /**
         * Process the message received from client
         */
        private String processMessage(String message) {
            if (message == null || message.isEmpty()) {
                return "ERROR: Empty message received";
            }

            String upperMessage = message.toUpperCase();
            int messageLength = message.length();

            return String.format("Message processed: '%s' (Length: %d)", upperMessage, messageLength);
        }
    }
}