/** Simple model class (encapsulation) that represents a logged-in user. */
public class User {
    private final String username;
    private final String fullName;
    private final boolean guest;

    public User(String username, String fullName) {
        this(username, fullName, false);
    }

    public User(String username, String fullName, boolean guest) {
        this.username = username;
        this.fullName = fullName;
        this.guest = guest;
    }

    public static User createGuest() {
        return new User("Guest", "Guest", true);
    }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public boolean isGuest() { return guest; }
}
