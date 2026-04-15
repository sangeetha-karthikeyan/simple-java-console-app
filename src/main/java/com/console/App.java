package com.console;

import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main entry point for the Simple Java Console Application.
 * Demonstrates message transmission between server and client ports.
 */
public class App {

    private static final int SERVER_PORT = 8888;
    private static final int NUM_THREADS = 2;
    private static ExecutorService executorService;

    public App() {
        executorService = Executors.newFixedThreadPool(NUM_THREADS);
    }

    /**
     * Main method - entry point of the application
     */
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Simple Java Console Application");
        System.out.println("Message Server/Client Communication");
        System.out.println("JDK 21 | Maven | Docker | Jenkins");
        System.out.println("========================================\n");

        App app = new App();
        app.run();
    }

    /**
     * Run the application - starts server or client based on user input
     */
    private void run() {
        System.out.println("Choose an option:");
        System.out.println("1. Start Server (port " + SERVER_PORT + ")");
        System.out.println("2. Start Client (connect to localhost:" + SERVER_PORT + ")");
        System.out.println("3. Exit");
        System.out.print("Enter your choice (1-3): ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1" -> startServer();
            case "2" -> startClient();
            case "3" -> {
                System.out.println("Exiting application...");
                shutdown();
            }
            default -> {
                System.out.println("Invalid choice. Please try again.");
                run();
            }
        }
    }

    /**
     * Start the message server
     */
    private void startServer() {
        System.out.println("\n[APP] Starting Message Server on port " + SERVER_PORT + "...");
        try {
            MessageServer server = new MessageServer(SERVER_PORT);
            executorService.submit(() -> {
                try {
                    server.start();
                } catch (IOException e) {
                    System.err.println("[APP] Error starting server: " + e.getMessage());
                }
            });
            
            // Keep server running
            System.out.println("[APP] Server started. Press Enter to shutdown server...");
            Scanner scanner = new Scanner(System.in);
            scanner.nextLine();
            server.shutdown();
            shutdown();
        } catch (IOException e) {
            System.err.println("[APP] Failed to create server: " + e.getMessage());
        }
    }

    /**
     * Start the message client
     */
    private void startClient() {
        System.out.println("\n[APP] Starting Message Client...");
        try {
            MessageClient client = new MessageClient("localhost", SERVER_PORT);
            if (client.connect()) {
                System.out.println("[APP] Connected to server successfully!");
                interactiveClientSession(client);
            } else {
                System.err.println("[APP] Failed to connect to server");
            }
        } catch (IOException e) {
            System.err.println("[APP] Error creating client: " + e.getMessage());
        }
    }

    /**
     * Interactive client session for sending messages to server
     */
    private void interactiveClientSession(MessageClient client) {
        Scanner scanner = new Scanner(System.in);
        String input;

        System.out.println("[APP] Connected to Message Server");
        System.out.println("[APP] Type 'quit' to disconnect\n");

        while (true) {
            System.out.print("Enter message: ");
            input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) {
                System.out.println("[APP] Disconnecting from server...");
                client.disconnect();
                shutdown();
                break;
            }

            if (input.isEmpty()) {
                System.out.println("[APP] Message cannot be empty. Try again.");
                continue;
            }

            try {
                String response = client.sendMessage(input);
                System.out.println("[SERVER RESPONSE] " + response + "\n");
            } catch (IOException e) {
                System.err.println("[APP] Error sending message: " + e.getMessage());
                break;
            }
        }
    }

    /**
     * Shutdown the application
     */
    private void shutdown() {
        System.out.println("[APP] Shutting down application...");
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
        System.out.println("[APP] Application terminated.");
    }

    public static int getServerPort() {
        return SERVER_PORT;
    }

    public static void setExecutorService(ExecutorService service) {
        executorService = service;
    }
}