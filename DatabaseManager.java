import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    // This will create a file named "chat_app.db" in your project folder
    private static final String DB_URL = "jdbc:sqlite:chat_app.db";

    /**
     * Connects to the DB and creates the 'users' table if it doesn't exist.
     * The Server will call this once when it starts up.
     */
    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                         " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         " username TEXT NOT NULL UNIQUE," +
                         " password TEXT NOT NULL" +
                         ");";
            stmt.execute(sql);
            System.out.println("Database and users table initialized.");
            
        } catch (SQLException e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }

    /**
     * Tries to register a new user in the database.
     * @param username The desired username.
     * @param password The desired password.
     * @return true if registration is successful, false if the username already exists.
     */
    public static boolean registerUser(String username, String password) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        
        // IMPORTANT: In a real app, you should hash the password!
        // For this project, we'll store it as plain text for simplicity.

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true; // Registration successful
            
        } catch (SQLException e) {
            // e.getErrorCode() == 19 often means UNIQUE constraint failed (username exists)
            System.err.println("Registration error: " + e.getMessage());
            return false; // Registration failed
        }
    }

    /**
     * Checks if a user's login credentials are valid.
     * @param username The username to check.
     * @param password The password to check.
     * @return true if the username exists and the password matches, false otherwise.
     */
    public static boolean validateLogin(String username, String password) {
        String sql = "SELECT password FROM users WHERE username = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            // Check if a user was found
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                return storedPassword.equals(password); // True if passwords match
            }
            
            return false; // User not found
            
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
            return false;
        }
    }
}