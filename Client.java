import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Client {
    
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 1234;

    public static void main(String[] args) {
        try {
            // --- 1. Connect to the server ---
            Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // --- 2. Start the GUI ---
            // We use SwingUtilities.invokeLater to make sure the GUI
            // is created on the correct thread (the Event Dispatch Thread).
            SwingUtilities.invokeLater(() -> {
                // Pass the connection streams to the LoginWindow
                new LoginWindow(socket, in, out);
            });

        } catch (Exception e) {
            // If we can't connect, show a popup error
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Could not connect to the server.", 
                                          "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}