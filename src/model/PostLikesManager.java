package src.model;
import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

import src.database.DBConnectionControl;
import src.database.DatabaseConnection;

public class PostLikesManager {

    private final String likesFilePath = "data/likes.txt";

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

    // Method to like an image
    public void likeImage(String username, String imageID) throws IOException {
        try(Connection conn = DatabaseConnection.getConnection()) {
            int userId = getUserId(username);
            int postId = getPostIdFromImageId(imageID, conn);

            if(userId == -1 || postId == -1) return;

            if(alreadyLiked(userId, imageID, conn)) return;

            DBConnectionControl.likePost(userId, postId, conn);
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean alreadyLiked(int userId, String imageId, Connection conn) throws SQLException {
        return false;
    }

    private int getPostIdFromImageId(String imageId, Connection conn) throws SQLException {
        String sql = """
            SELECT postId
            FROM Post
            WHERE imagePath LIKE ?
        """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, "%" + imageId + "%");

        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getInt("postId");
        }

        return -1;
    }
}
