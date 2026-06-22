package src.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.sql.Statement;

public class DBConnectionControl {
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
        System.out.println("10. View most liked post per user");
        System.out.println("11. View user with highest followers to following ratio");
        System.out.println("12. View month with the highest number of posts");
        System.out.println("13. Exit");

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
                viewMostLikedPostForAllUsers(conn);
                return true;

            case 11:
                findUserWithHighestRatioOfFollowersToFollowing(conn);
                return true;

            case 12:
                findMonthWithTheHighestNumberOfPosts(conn);
                return true;

            case 13:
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

    public static boolean doesUsernameExist(String username, Connection conn) throws SQLException {
        String sql = "SELECT * FROM QuackUser WHERE username = ?";

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);

        ResultSet rs = stmt.executeQuery();

        return rs.next();
    }

    public static int getLikeCount(int postId, Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) AS likeCount FROM UserLike WHERE postId = ?";

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, postId);

        ResultSet rs = stmt.executeQuery();

        if(rs.next())
            return rs.getInt("likeCount");

        return 0;
    }

    public static void viewMostLikedPostForAllUsers(Connection conn) throws SQLException {
        String sql = """
                SELECT u.userId, u.username, p.postId, p.caption, p.likeCount
                FROM QuackUser u
                JOIN (
                    SELECT userId, postId, caption, likeCount,
                        RANK() OVER (PARTITION BY userId ORDER BY likeCount DESC) AS rnk
                    FROM(
                        SELECT p.userId, p.postId, p.caption, COUNT(l.userId) AS likeCount
                        FROM Post p
                        LEFT JOIN UserLike l on p.postId = l.postId
                        GROUP BY p.userId, p.postId, p.caption
                    ) t
                ) p ON u.userId = p.userId
                WHERE p.rnk = 1;
                """;
        PreparedStatement stmt = conn.prepareStatement(sql);
        
        ResultSet rs = stmt.executeQuery();

        while(rs.next()) {
            System.out.println(
                rs.getString("username") + 
                " (" + rs.getInt("userId") + ") " +
                "Post: " + rs.getInt("postId") +
                " Caption: " + rs.getString("caption") +
                " Like Count: " + rs.getInt("likeCount")
            );
        }
    }

    public static void findUserWithHighestRatioOfFollowersToFollowing(Connection conn) throws SQLException {
        String sql = """
                SELECT u.userId, u.username, COUNT(f1.followerId) / COUNT(f2.followeeId) AS ratio
                FROM QuackUser u
                LEFT JOIN Follow f1 ON u.userId = f1.followeeId
                LEFT JOIN Follow f2 ON u.userId = f2.followerId
                GROUP BY u.userId, u.username
                HAVING COUNT(f2.followeeId) > 0
                ORDER BY ratio DESC LIMIT 1;
                """;
        
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        if(rs.next()) {
            System.out.println(
                rs.getString("username") +
                " (" + rs.getInt("userId") + ") " +
                rs.getDouble("ratio")
            );
        }
    }

    public static void findMonthWithTheHighestNumberOfPosts(Connection conn) throws SQLException {
        String sql = """
                SELECT MONTH(createdAt) AS month, COUNT(*) AS postCount
                FROM POST
                GROUP BY month
                ORDER BY postCount DESC LIMIT 1;
                """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        if(rs.next()) {
            String month = "";
            switch(rs.getInt("month")) {
                case 1 -> month = "January";
                case 2 -> month = "February";
                case 3 -> month = "March";
                case 4 -> month = "April";
                case 5 -> month = "May";
                case 6 -> month = "June";
                case 7 -> month = "July";
                case 8 -> month = "August";
                case 9 -> month = "September";
                case 10 -> month = "October";
                case 11 -> month = "November";
                case 12 -> month = "December";
            }

            System.out.println(month);
        }
    }
}


