package src.model;

import src.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificationStore {

	public List<Notification> findNotificationsFor(int userId) {
		List<Notification> result = new ArrayList<>();

		try(Connection conn = DatabaseConnection.getConnection()) {
			String sql = """
					SELECT n.recipientId, n.responsibleForNotificationId, n.postId, n.notificationText, n.createdAt,
					u.username AS actorName
					FROM Notification n
					JOIN QuackUser u ON n.responsibleForNotificationId = u.userId
					WHERE n.recipientId = ?
					ORDER BY n.createdAt DESC
					""";

			PreparedStatement stmt = conn.prepareStatement(sql);

			stmt.setInt(1, userId);

			ResultSet rs = stmt.executeQuery();

			while(rs.next()) {

				Timestamp ts = rs.getTimestamp("createdAt");
				String dateStr = "";

				if(ts != null)
					dateStr = ts.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
				result.add(new Notification(
					SessionStore.getLoggedInUsername(),
					rs.getString("actorName"),
					String.valueOf(rs.getInt("postId")),
					dateStr
				));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return result;
	}

	public void addNotification(int recipientId, int responsibleForNotificationId, int postId, String notificationText) {
		try(Connection conn = DatabaseConnection.getConnection()) {
			String sql = """
				INSERT INTO Notification (recipientId, responsibleForNotificationId, postId, notificationText)
				VALUES (?, ?, ?, ?)
				""";

			PreparedStatement stmt = conn.prepareStatement(sql);

			stmt.setInt(1, recipientId);
			stmt.setInt(2, responsibleForNotificationId);
			stmt.setInt(3, postId);
			stmt.setString(4, notificationText);

			stmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		
	}
}
