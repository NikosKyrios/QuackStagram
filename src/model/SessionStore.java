package src.model;


public class SessionStore {
    private static int loggedInUserId = -1;
    private static String loggedInUsername;

    public static void setLoggedInUser(int userId, String username) {
        loggedInUserId = userId;
        loggedInUsername = username;
    }

    public static int getLoggedInUserId() { return loggedInUserId; }
    public static String getLoggedInUsername() { return loggedInUsername; }
}
