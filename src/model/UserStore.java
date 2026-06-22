package src.model;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import src.database.DBConnectionControl;
import src.database.DatabaseConnection;

public class UserStore {

    private int getUserId(String username) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT userId FROM QuackUser WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("userId");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public ProfileData loadProfile(String viewedUsername) {
        String loggedInUsername = SessionStore.getLoggedInUsername();

        int viewedUserId = getUserId(viewedUsername);
        int loggedInUserId = SessionStore.getLoggedInUserId();

        int postCount = countPosts(viewedUserId);
        int followerCount = countFollowers(viewedUserId);
        int followingCount = countFollowing(viewedUserId);
        String bio = findBio(viewedUserId);

        boolean isCurrentUser = viewedUserId == loggedInUserId;
        boolean followedByLoggedInUser =
                loggedInUsername != null
                && !isCurrentUser
                && isFollowing(loggedInUserId, viewedUserId);

        return new ProfileData(
                viewedUsername,
                bio,
                postCount,
                followerCount,
                followingCount,
                isCurrentUser,
                followedByLoggedInUser
        );
    }

    private int countPosts(int userId) {
        int count = 0;

        try(Connection conn = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT COUNT(*) AS postCount
                    FROM Post p
                    JOIN QuackUser u ON p.userId = u.userId
                    WHERE u.userId = ?
                    """;
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) {
                count = rs.getInt("postCount");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }

    private int countFollowers(int userId) {
        int followers = 0;

        try(Connection conn = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT COUNT(*) AS followerCount
                    FROM Follow f
                    JOIN QuackUser u ON f.followeeId = u.userId
                    WHERE u.userId = ?
                    """;
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) {
                followers = rs.getInt("followerCount");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return followers;
    }

    private int countFollowing(int userId) {
        int followingCount = 0;

        try(Connection conn = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT COUNT(*) AS followingCount
                    FROM Follow f
                    JOIN QuackUser u ON f.followerId = u.userId
                    WHERE u.userId = ?
                    """;
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) {
                followingCount = rs.getInt("followingCount");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return followingCount;
    }

    private String findBio(int userId) {
        String bio = "";

        try(Connection conn = DatabaseConnection.getConnection()) {
            String sql = """
                    SELECT bio
                    FROM QuackUser u
                    WHERE u.userId = ?
                    """;
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) {
                bio= rs.getString("bio");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bio;
    }

    public boolean isFollowing(int followerId, int followeeId) {

        String sql = """
                SELECT 1
                FROM Follow f
                JOIN QuackUser u1 ON f.followerId = u1.userId
                JOIN QuackUSer u2 ON f.followeeId = u2.userId
                WHERE u1.username = ? AND u2.username = ?
                """;
            
        try(Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, followerId);
            stmt.setInt(2, followeeId);

            ResultSet rs = stmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }


    
    public void followUser(String followerUsername, String followeeUsername) {
        int followerId = getUserId(followerUsername);
        int followeeId = getUserId(followeeUsername);
        try(Connection conn = DatabaseConnection.getConnection()) {
            DBConnectionControl.followUser(followerId, followeeId, conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}