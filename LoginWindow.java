import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class LoginWindow extends JFrame implements ActionListener {

    // Network streams
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    // GUI Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    /**
     * Constructor
     * It takes the connection streams from the Client class.
     */
    public LoginWindow(Socket socket, BufferedReader in, PrintWriter out) {
        this.socket = socket;
        this.in = in;
        this.out = out;

        // --- Set up the window (JFrame) ---
        setTitle("Login / Register");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // --- Create a panel for labels and text fields ---
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding

        fieldsPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        fieldsPanel.add(usernameField);

        fieldsPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        fieldsPanel.add(passwordField);

        // --- Create a panel for the buttons ---
        JPanel buttonPanel = new JPanel(); // Uses FlowLayout by default
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        // --- Add the panels to the window ---
        add(fieldsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Make the window visible ---
        setVisible(true);
    }

    /**
     * This method is called when a button is clicked.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (e.getSource() == loginButton) {
                // --- Handle Login ---
                out.println("1"); // Send "1" for login
                out.println(username);
                out.println(password);

                String response = in.readLine(); // Read server's response
                
                if (response.startsWith("LOGIN_SUCCESS")) {
                    // Open the main chat window
                    // We pass the streams to the new window
                    new ChatWindow(socket, in, out, username);
                    // Close this login window
                    dispose();
                } else {
                    // Show error message
                    JOptionPane.showMessageDialog(this, "Login failed. Invalid username or password.", "Login Error", JOptionPane.ERROR_MESSAGE);
                }

            } else if (e.getSource() == registerButton) {
                // --- Handle Register ---
                out.println("2"); // Send "2" for register
                out.println(username);
                out.println(password);

                String response = in.readLine(); // Read server's response
                
                if (response.startsWith("REGISTER_SUCCESS")) {
                    // Show success message
                    JOptionPane.showMessageDialog(this, "Registration successful! Please log in.", "Registration Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // Show error message
                    JOptionPane.showMessageDialog(this, "Registration failed. Username may be taken.", "Registration Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error connecting to server: " + ex.getMessage(), "Network Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}