package src.model;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import src.database.DatabaseConnection;

public class PostStore {
    private final Path uploadedDir = Paths.get("img", "uploaded");
    private final Path imageDetailsFile = Paths.get("img", "image_details.txt");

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

    public void saveUploadedPost(String username, File selectedFile, String caption) {
        String extension = getFileExtension(selectedFile);
        String newFileName = username + "_" + System.currentTimeMillis() + "." + extension;

        try {
            Path destPath = uploadedDir.resolve(newFileName);
            Files.copy(selectedFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);

            saveImageInfo(destPath.toString(), getUserId(username), caption);
        } catch (IOException e) {
            throw new RuntimeException("Could not save uploaded post", e);
        }
    }


    private void saveImageInfo(String imageId, int userId, String caption) {
        try(Connection conn = DatabaseConnection.getConnection()) {
            String sql = """
                    INSERT INTO Post (userId, imagePath, caption, createdAt)
                    VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                    """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, imageId);
            stmt.setString(3, caption);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not write image metadata", e);
        }
    }

    private String getFileExtension(File file) {
        String fileName = file.getName();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1);
        }
        return "png";
    }
}