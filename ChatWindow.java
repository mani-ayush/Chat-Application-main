import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatWindow extends JFrame implements ActionListener {

    // Network streams
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    // GUI Components
    private JTextArea messageArea;
    private JTextField messageField;
    private JButton sendButton;

    /**
     * Constructor
     * Takes the streams and the username from the LoginWindow.
     */
    public ChatWindow(Socket socket, BufferedReader in, PrintWriter out, String username) {
        this.socket = socket;
        this.in = in;
        this.out = out;

        // --- Set up the window (JFrame) ---
        setTitle("Chat Application | Logged in as: " + username);
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // --- Create the main message area ---
        messageArea = new JTextArea();
        messageArea.setEditable(false); // User can't type here
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(messageArea); // Add a scroll bar
        add(scrollPane, BorderLayout.CENTER);

        // --- Create the bottom panel for sending messages ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        messageField = new JTextField();
        sendButton = new JButton("Send");

        // Add action listeners to both the field (for pressing Enter) and the button
        messageField.addActionListener(this);
        sendButton.addActionListener(this);

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Start the message-listening thread ---
        // This is crucial. It runs a separate task to listen for server messages.
        startMessageListener();

        // --- Make the window visible ---
        setVisible(true);
    }

    /**
     * This method is called when the user hits Enter or clicks "Send".
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        // Get text from the message field
        String message = messageField.getText();
        if (!message.isEmpty()) {
            out.println(message); // Send the message to the server
            messageField.setText(""); // Clear the field
        }
    }

    /**
     * Creates and starts a new thread.
     * This thread will run in the background, in an infinite loop,
     * waiting for messages from the server.
     */
    private void startMessageListener() {
        Thread listenerThread = new Thread(() -> {
            try {
                String serverMessage;
                // Loop forever, reading messages from the server
                while ((serverMessage = in.readLine()) != null) {
                    // Append the message to the text area
                    // We use SwingUtilities.invokeLater to safely update the GUI from another thread
                    String finalServerMessage = serverMessage;
                    SwingUtilities.invokeLater(() -> {
                        messageArea.append(finalServerMessage + "\n");
                        // Auto-scroll to the bottom
                        messageArea.setCaretPosition(messageArea.getDocument().getLength());
                    });
                }
            } catch (IOException e) {
                // This happens when the server disconnects
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Lost connection to the server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                });
            }
        });
        listenerThread.start();
    }
}