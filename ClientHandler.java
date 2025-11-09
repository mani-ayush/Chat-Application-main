import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread {
    private Socket clientSocket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try {
            // Setup streams
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            // --- START UPDATED LOGIN/REGISTER LOGIC ---
            
            boolean loggedIn = false;
            while (!loggedIn) {
                // Wait for client's choice (1 or 2)
                String choice = in.readLine(); 

                if ("1".equals(choice)) { // Handle Login
                    String user = in.readLine(); // Wait for username
                    String pass = in.readLine(); // Wait for password

                    if (DatabaseManager.validateLogin(user, pass)) {
                        this.username = user; // Set username for this handler
                        loggedIn = true;
                        out.println("LOGIN_SUCCESS"); // Send success signal
                        System.out.println(username + " has logged in.");
                    } else {
                        out.println("LOGIN_FAIL: Invalid username or password.");
                    }

                } else if ("2".equals(choice)) { // Handle Register
                    String user = in.readLine(); // Wait for username
                    String pass = in.readLine(); // Wait for password

                    if (DatabaseManager.registerUser(user, pass)) {
                        out.println("REGISTER_SUCCESS: Please login now.");
                    } else {
                        out.println("REGISTER_FAIL: Username may already be taken.");
                    }
                }
            }
            // --- END UPDATED LOGIN/REGISTER LOGIC ---

            // This part is the same as before
            Server.broadcastMessage(username + " has joined the chat!", this);

            String inputLine;
            // Read messages from the client and broadcast them
            while ((inputLine = in.readLine()) != null) {
                String message = "[" + username + "]: " + inputLine;
                System.out.println("Received from " + username + ": " + inputLine);
                Server.broadcastMessage(message, this);
            }

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            // Client has disconnected
            if (username != null) {
                Server.broadcastMessage(username + " has left the chat.", this);
            }
            Server.removeClient(this);
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Method to send a message to this specific client
    public void sendMessage(String message) {
        out.println(message);
    }
}