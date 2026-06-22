package src.model;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import src.database.DatabaseConnection;

public class UserRelationshipManager {

    // Method to follow a user
    public void followUser(int followerId, int followedId) throws IOException {
        String checkSQL = "SELECT 1 FROM Follow WHERE followerId = ? AND followeeId = ?";
        String insertSQL = "INSERT INTO Follow (followerId, followeeId) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement checkStatement = connection.prepareStatement(checkSQL)) {
                checkStatement.setInt(1, followerId);
                checkStatement.setInt(2, followedId);

                ResultSet rs = checkStatement.executeQuery();

                if (rs.next()) {
                    return;
                }
            }
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSQL)) {
                insertStatement.setInt(1, followerId);
                insertStatement.setInt(2, followedId);
                insertStatement.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    


    // Method to get the list of followers for a user
    public List<Integer> getFollowers(int userId) throws IOException {
        List<Integer> followers = new ArrayList<>();

        String sql = "SELECT followerId FROM Follow WHERE followeeId = ?";
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                followers.add(resultSet.getInt("followerId"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return followers;
    }

    // Method to get the list of users a user is following
    public List<Integer> getFollowing(int userId) {
        List<Integer> following = new ArrayList<>();

        String sql = "SELECT followeeId FROM Follow WHERE followerId = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                following.add(rs.getInt("followeeId"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return following;
    }
}
