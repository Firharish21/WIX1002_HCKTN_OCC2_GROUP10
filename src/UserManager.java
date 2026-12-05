/**
 * UserManager - stores all user accounts in a plain User[] array with an
 * int counter, and handles login, registration and removal using loops.
 */
public class UserManager {

    private User[] users = new User[20];
    private int userCount = 0;

    /** Adds a user, making the array bigger if it is full. */
    public void addUser(User u) {
        if (userCount == users.length) {
            User[] bigger = new User[users.length * 2];
            for (int i = 0; i < userCount; i++) {
                bigger[i] = users[i];
            }
            users = bigger;
        }
        users[userCount] = u;
        userCount++;
    }

    /** Finds a user by username (ignores case), or returns null. */
    public User findUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(username)) {
                return users[i];
            }
        }
        return null;
    }

    /** Returns the user if the username and password are correct, otherwise null. */
    public User login(String username, String password) {
        User u = findUser(username);
        if (u != null && u.checkPassword(password)) {
            return u;
        }
        return null;
    }

    /** Removes a user by shifting the rest of the array left. */
    public boolean removeUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(username)) {
                for (int j = i; j < userCount - 1; j++) {
                    users[j] = users[j + 1];
                }
                userCount--;
                users[userCount] = null;
                return true;
            }
        }
        return false;
    }

    /** A valid username is 3-15 letters, digits or underscores. */
    public static boolean isValidUsername(String username) {
        return username.matches("[A-Za-z0-9_]{3,15}");
    }

    public int getUserCount() { return userCount; }
    public User getUser(int index) { return users[index]; }
}
