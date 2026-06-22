CREATE TABLE QuackUser (
    userId INT AUTO_INCREMENT PRIMARY KEY, 
    username VARCHAR(50) NOT NULL UNIQUE, 
    password VARCHAR(255) NOT NULL,
    bio VARCHAR(255),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Post (
    postId INT AUTO_INCREMENT PRIMARY KEY,
    userId INT NOT NULL,
    imagePath VARCHAR(255),
    caption VARCHAR(100),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (userId) REFERENCES QuackUser(userId) ON DELETE CASCADE
);

CREATE TABLE UserLike (
    userId INT NOT NULL,
    postId INT NOT NULL,
    likedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (userId, postId),
    FOREIGN KEY (userId) REFERENCES QuackUser(userId) ON DELETE CASCADE,
    FOREIGN KEY (postId) REFERENCES Post(postId) ON DELETE CASCADE
);

CREATE TABLE Follow (
    followerId INT NOT NULL,
    followeeId INT NOT NULL,
    followedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (followerId, followeeId),
    FOREIGN KEY (followerId) REFERENCES QuackUser(userId) ON DELETE CASCADE,
    FOREIGN KEY (followeeId) REFERENCES QuackUser(userId) ON DELETE CASCADE
);

CREATE TABLE Comment (
    commentId INT AUTO_INCREMENT PRIMARY KEY,
    userId INT NOT NULL,
    postId INT NOT NULL,
    commentText VARCHAR(255),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (userId) REFERENCES QuackUser(userId) ON DELETE CASCADE,
    FOREIGN KEY (postId) REFERENCES Post(postId) ON DELETE CASCADE
);

CREATE TABLE Notification (
    notificationId INT AUTO_INCREMENT PRIMARY KEY,
    recipientId INT NOT NULL,
    responsibleForNotificationId INT NOT NULL,
    postId INT NOT NULL,
    notificationText VARCHAR(255),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recipientId) REFERENCES QuackUser(userId) ON DELETE CASCADE,
    FOREIGN KEY (responsibleForNotificationId) REFERENCES QuackUser(userId) ON DELETE CASCADE,
    FOREIGN KEY (postId) REFERENCES Post(postId) ON DELETE CASCADE
);

INSERT INTO QuackUser(username, password, bio, createdAt)
VALUES ('checkpointmember', 'checkpoint12345', 'Checkpoint user', DEFAULT);

INSERT INTO QuackUser(username, password, bio, createdAt)
VALUES ('JOEjoeBizzare', 'password', 'I like Maastricht', DEFAULT);

INSERT INTO QuackUser(username, password, bio, createdAt)
VALUES ('GeorgeCena', 'youCanSeeMe', 'Joe is so weird', DEFAULT);

INSERT INTO QuackUser(username, password, bio, createdAt)
VALUES ('ALiteralMicrowave', 'microwave', 'Mmmmmmmmmmmmmmmmmmmm, Beep! Beep! Beep!', DEFAULT);

INSERT INTO QuackUser(username, password, bio, createdAt)
VALUES ('Gentleman', 'teaAndBiscuitsPlease', 'Here you are', DEFAULT);

INSERT INTO QuackUser(username, password, bio, createdAt)
VALUES ('Shrek', 'onionlayers', 'get out of my cave', DEFAULT);

INSERT INTO Post(userId, imagePath, caption, createdAt)
VALUES(2, 'China.png', 'CHINA WAS SO FUN', DEFAULT);

INSERT INTO Post(userId, imagePath, caption, createdAt)
VALUES(4, 'tea.png', 'Simply delightful Tea', DEFAULT);

INSERT INTO UserLike(userId, postId, likedAt)
VALUES(3, 1, DEFAULT);

INSERT INTO UserLike(userId, postId, likedAt)
VALUES(1, 2, DEFAULT);

INSERT INTO UserLike(userId, postId, likedAt)
VALUES(5, 2, DEFAULT);

INSERT INTO Follow(followerId, followeeId, followedAt)
VALUES(1, 2, DEFAULT);

INSERT INTO Follow(followerId, followeeId, followedAt)
VALUES(2, 1, DEFAULT);

INSERT INTO Follow(followerId, followeeId, followedAt)
VALUES(1, 3, DEFAULT);

INSERT INTO Follow(followerId, followeeId, followedAt)
VALUES(2, 3, DEFAULT);

INSERT INTO Follow(followerId, followeeId, followedAt)
VALUES(4, 3, DEFAULT);

INSERT INTO Follow(followerId, followeeId, followedAt)
VALUES(5, 3, DEFAULT);

INSERT INTO Comment(userId, postId, commentText, createdAt)
VALUES(3, 1, 'Mmmmmmmmm BEEP', DEFAULT);

SELECT * FROM Post WHERE userId = 2;
SELECT postId, COUNT(*) 
FROM UserLike 
GROUP BY postId;

CREATE INDEX idx_post_userId ON Post(userId); 
CREATE INDEX idx_userlike_postId ON UserLike(postId);