DROP PROCEDURE IF EXISTS GetUserPostCount;
DROP FUNCTION IF EXISTS CountLikes;
DROP TRIGGER IF EXISTS after_like_insert;
DROP TRIGGER IF EXISTS after_like_delete;

DELIMITER //
CREATE PROCEDURE GetUserPostCount(IN userInput INT)
BEGIN
    SELECT userId, COUNT(*) AS postCount
    FROM Post
    WHERE userId = userInput
    GROUP BY userId;
END //

DELIMITER ;

DELIMITER //
CREATE FUNCTION CountLikes(post INT)
RETURNS INT
DETERMINISTIC
BEGIN
    DECLARE likeCount INT;
    SELECT COUNT(*) INTO likeCount FROM UserLike
    WHERE postId = post;
    RETURN likeCount;
END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER after_like_insert
AFTER INSERT ON UserLike
FOR EACH ROW
BEGIN
    DECLARE ownerId INT;
    SELECT userId
    INTO ownerId
    FROM Post
    WHERE postId = NEW.postId;

    INSERT INTO Notification (recipientId, responsibleForNotificationId, postId, notificationText)
    VALUES (ownerId,NEW.userId, NEW.postId, 'Your post received a new like');

END //
DELIMITER ;

DELIMITER //

CREATE TRIGGER after_like_delete
AFTER DELETE ON UserLike
FOR EACH ROW
BEGIN
    
END //
DELIMITER ;