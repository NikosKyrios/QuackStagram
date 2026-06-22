package src.database;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

import java.util.Scanner;

public class DBConnectionTest {

    private static boolean programRunning = true;

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/quackstagram";
        String user = "javauser";
        String password = "1234";
        while(programRunning) {
            try {
                Connection connection = DriverManager.getConnection(url, user, password);
                System.out.println("Connection successful");

                while(controlPanel(connection)) {}

                connection.close();

            } catch (Exception e) {
                System.err.println("Database error: " + e.getMessage());
            }
        }
    }

    public static boolean controlPanel(Connection conn) throws SQLException {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Please select an option:");
        System.out.println("1. Register a new user");
        System.out.println("2. Create a new post");
        System.out.println("3. Like a post");
        System.out.println("4. Follow a user");
        System.out.println("5. Add a comment");
        System.out.println("6. View active users");
        System.out.println("7. View popular posts");
        System.out.println("8. View notifications:");
        System.out.println("9. View feed:");
        System.out.println("8. Exit");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                System.out.println("Enter new username: ");
                String username = scanner.nextLine();

                System.out.println("Enter new password: ");
                String password = scanner.nextLine();

                System.out.println("Enter new bio: ");
                String bio = scanner.nextLine();

                registerUser(username, password, bio, conn);
                return true;

            case 2:
                System.out.println("Enter user ID: ");
                int userId = scanner.nextInt();
                scanner.nextLine();

                System.out.println("Enter image path: ");
                String imagePath = scanner.nextLine();

                System.out.println("Enter caption: ");
                String caption = scanner.nextLine();

                createPost(userId, imagePath, caption, conn);
                return true;
            case 3:
                System.out.println("Enter user ID: ");
                int likerId = scanner.nextInt();
                scanner.nextLine();

                System.out.println("Enter post ID: ");
                int postIdToLike = scanner.nextInt();
                scanner.nextLine();

                likePost(likerId, postIdToLike, conn);
                return true;
            case 4:
                System.out.println("Enter follower ID: ");
                int followerId = scanner.nextInt();
                scanner.nextLine();

                System.out.println("Enter followee ID: ");
                int followeeId = scanner.nextInt();
                scanner.nextLine();

                followUser(followerId, followeeId, conn);
                return true;

            case 5:
                System.out.println("Enter user ID: ");
                int commenterId = scanner.nextInt();
                scanner.nextLine();

                System.out.println("Enter post ID: ");
                int postIdToComment = scanner.nextInt();
                scanner.nextLine(); 

                System.out.println("Enter comment text: ");
                String commentText = scanner.nextLine();

                addComment(commenterId, postIdToComment, commentText, conn);
                return true;
            case 6:
                viewActiveUsers(conn);
                return true;

            case 7: 
                viewPopularPosts(conn);
                return true;

            case 8: 
                System.out.println("Enter user ID to view notifications: ");
                int notificationUserId = scanner.nextInt();
                scanner.nextLine();

                viewNotifications(conn, notificationUserId);
                return true;
            
            case 9:
                System.out.println("Enter user ID to view feed: ");
                int feedUserId = scanner.nextInt();
                scanner.nextLine();

                viewFeed(conn, feedUserId);
                return true;

            case 10:
                System.out.println("Exiting...");
                programRunning = false;
                return false; 

            default:
                System.out.println("Invalid option");
                return true;
        }
    }

    public static void registerUser(String username, String password, String bio, Connection conn) throws SQLException{
        String sql = "INSERT INTO QuackUser (username, password, bio) VALUES (?, ?, ?)";

        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.setString(3, bio);

        stmt.executeUpdate();
        System.out.println("User: " + username + " registered successfully with bio:" + bio + " and password: " + password);
    }

    public static void createPost(int userId, String imagePath, String caption, Connection conn) throws SQLException {
        String sql = "INSERT INTO Post (userId, imagePath, caption) VALUES (?, ?, ?)";

        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setInt(1, userId);
        stmt.setString(2, imagePath);
        stmt.setString(3, caption);

        stmt.executeUpdate();
        System.out.println("Post created successfully with image path: " + imagePath + " and caption: " + caption);
    }

    public static void likePost(int userId, int postId, Connection conn) throws SQLException {
        String sql = "INSERT INTO UserLike (userId, postId) VALUES (?, ?)";

        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setInt(1, userId);
        stmt.setInt(2, postId);

        stmt.executeUpdate();
        System.out.println("Post: " + postId + " liked successfully by user: " + userId);
    }

    public static void followUser(int followerId, int followeeId, Connection conn) throws SQLException {
        String sql = "INSERT INTO Follow (followerId, followeeId) VALUES (?, ?)";

        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setInt(1, followerId);
        stmt.setInt(2, followeeId);

        stmt.executeUpdate();
        System.out.println("User: " + followerId + " is now following user: " + followeeId);
    }

    public static void addComment(int userId, int postId, String commentText, Connection conn) throws SQLException {
        String sql = "INSERT INTO Comment (userId, postId, commentText) VALUES (?, ?, ?)";

        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setInt(1, userId);
        stmt.setInt(2, postId);
        stmt.setString(3, commentText);

        stmt.executeUpdate();
        System.out.println("Comment: " + commentText + " added successfully by user: " + userId + " to post: " + postId);
    }

    public static void viewActiveUsers(Connection conn) throws SQLException {
        String sql = "SELECT * FROM ActiveUsers";

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("Active Users:");
        while (rs.next()) {
            int userId = rs.getInt("userId");
            String username = rs.getString("username");
            int followingCount = rs.getInt("followingCount");

            System.out.println("User ID: " + userId + ", Username: " + username + ", Following Count: " + followingCount);
        }
        rs.close();
        stmt.close();
    }

    public static void viewPopularPosts(Connection conn) throws SQLException {
        String sql = "SELECT * FROM PopularPosts";

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("Popular Posts:");
        while (rs.next()) {
            int postId = rs.getInt("postId");
            String imagePath = rs.getString("imagePath");
            int likeCount = rs.getInt("likeCount");

            System.out.println("Post ID: " + postId + ", Image Path: " + imagePath + ", Like Count: " + likeCount);
        }
        rs.close();
        stmt.close();
    }

    public static void viewNotifications(Connection conn, int userId) throws SQLException {
        String sql = "SELECT * FROM Notification WHERE recipientId = ? ORDER BY createdAt DESC";

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);

        ResultSet rs = stmt.executeQuery();

        System.out.println("Notifications:");
        while (rs.next()) {
            String text = rs.getString("notificationText");
            int postId = rs.getInt("postId");

            System.out.println("- " + text + " (post " + postId + ")");
        }

        rs.close();
        stmt.close();
    }

    public static void viewFeed(Connection conn, int userId) throws SQLException {
        String sql = """
            SELECT p.postId, p.userId, p.imagePath, p.caption
            FROM Post p
            JOIN Follow f ON p.userId = f.followeeId
            WHERE f.followerId = ?
            ORDER BY p.createdAt DESC
        """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);

        ResultSet rs = stmt.executeQuery();

        System.out.println("Feed:");
        while (rs.next()) {
            System.out.println(
                "Post " + rs.getInt("postId") +
                " by User " + rs.getInt("userId") +
                " | " + rs.getString("caption")
            );
        }
    }
}
