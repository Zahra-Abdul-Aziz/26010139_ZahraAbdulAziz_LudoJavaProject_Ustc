import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * FILE HANDLING #1 - Registration and Login using a text file (data/users.txt).
 *
 * Each line of the file is one user:
 *     username|SHA-256 hash of password|full name|registration date
 *
 * - register()  -> WRITES (appends) a new line to the file
 * - login()     -> READS the file line by line and compares the username + hash
 */
public class UserManager {
    private static final File DATA_DIR = new File("data");
    private static final File USER_FILE = new File(DATA_DIR, "users.txt");

    public UserManager() {
        // java.io.File: create the folder and file if they do not exist yet
        try {
            if (!DATA_DIR.exists()) DATA_DIR.mkdirs();
            if (!USER_FILE.exists()) USER_FILE.createNewFile();
        } catch (IOException e) {
            System.out.println("Could not create user file: " + e.getMessage());
        }
    }

    /** Returns null when registration succeeded, otherwise an error message. */
    public String register(String fullName, String username, String password, String confirm) {
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty())
            return "All fields are required.";
        if (!username.matches("[A-Za-z0-9_]{3,15}"))
            return "Username: 3-15 letters, digits or underscore.";
        if (username.equalsIgnoreCase("guest"))
            return "This username is reserved. Please choose another.";
        if (fullName.contains("|"))
            return "Name cannot contain the '|' character.";
        if (password.length() < 4)
            return "Password must be at least 4 characters.";
        if (!password.equals(confirm))
            return "Passwords do not match.";
        if (userExists(username))
            return "Username already taken.";

        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        // 'true' = APPEND mode, so old users are not erased
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE, true))) {
            bw.write(username + "|" + hash(password) + "|" + fullName + "|" + date);
            bw.newLine();
        } catch (IOException e) {
            return "File error: " + e.getMessage();
        }
        return null;
    }

    /** Returns the User when the credentials are correct, otherwise null. */
    public User login(String username, String password) {
        String hashed = hash(password);
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 3 && p[0].equalsIgnoreCase(username) && p[1].equals(hashed)) {
                    return new User(p[0], p[2]);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read user file: " + e.getMessage());
        }
        return null;
    }

    public boolean userExists(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                if (p.length > 0 && p[0].equalsIgnoreCase(username)) return true;
            }
        } catch (IOException e) {
            System.out.println("Could not read user file: " + e.getMessage());
        }
        return false;
    }

    /** Passwords are never stored as plain text - only their SHA-256 hash. */
    private static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
