DROP VIEW IF EXISTS ActiveUsers;
DROP VIEW IF EXISTS PopularPosts;
DROP VIEW IF EXISTS PopularUsers;

CREATE VIEW ActiveUsers AS
SELECT
    u.userId,
    u.username,
    COUNT(f.followeeId) AS followingCount
FROM QuackUser u
JOIN Follow f ON u.userId = f.followerId
GROUP BY u.userId, u.username
HAVING COUNT(f.followeeId) >= 3;


CREATE VIEW PopularPosts AS
SELECT
    p.postId,
    p.userId,
    p.imagePath,
    COUNT(l.postId) AS likeCount
FROM Post p
LEFT JOIN UserLike l ON p.postId = l.postId
GROUP BY p.postId, p.userId, p.imagePath
HAVING COUNT(l.postId) >= 3;


CREATE VIEW PopularUsers AS
SELECT
    u.userId,
    u.username,
    COUNT(f.followerId) AS followersCount
FROM QuackUser u
JOIN Follow f ON u.userId = f.followeeId
GROUP BY u.userId, u.username
HAVING COUNT(f.followerId) >= 3;