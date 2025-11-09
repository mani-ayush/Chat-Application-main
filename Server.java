import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    // Port to run the server on
    private static final int PORT = 1234;
    
    // List to store all client handlers (threads)
    private static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        
        // This is the new line to set up the database
        DatabaseManager.initializeDatabase(); 

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Chat Server is listening on port " + PORT);

            while (true) {
                // Wait for a new client to connect
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());

                // Create a new thread (ClientHandler) to handle this client
                ClientHandler clientThread = new ClientHandler(clientSocket);
                clients.add(clientThread);
                clientThread.start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    // Method to send a message to all connected clients
    public static void broadcastMessage(String message, ClientHandler excludeUser) {
        for (ClientHandler client : clients) {
            
                client.sendMessage(message);
            
        }
    }

    // Method to remove a client when they disconnect
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Client disconnected. Total clients: " + clients.size());
    }
}