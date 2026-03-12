package com.example.Social_media.repository;

import com.example.Social_media.model.Comment;
import com.example.Social_media.model.Post;
import com.example.Social_media.model.User;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AppUserRepository {
    private final DataSource dataSource;

    public AppUserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT 1 FROM app_users WHERE username = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("Error checking username", e);
        }
    }

    public void saveUser(String username, String password) {
        String sql = "INSERT INTO app_users (username, password, profile_picture_url) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, null);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving user", e);
        }
    }

    public User findByUsernameAndPassword(String username, String password) {
        String sql = "SELECT * FROM app_users WHERE username = ? AND password = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user", e);
        }
    }

    public User findUserById(int userId) {
        String sql = "SELECT * FROM app_users WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by id", e);
        }
    }

    public void updateProfilePicture(int userId, String url) {
        String sql = "UPDATE app_users SET profile_picture_url = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, url);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating profile picture", e);
        }
    }

    public int countPosts(int userId) {
        String sql = "SELECT COUNT(*) FROM posts WHERE user_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error counting posts", e);
        }
    }

    public int countFollowers(int userId) {
        String sql = "SELECT COUNT(*) FROM follows WHERE following_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error counting followers", e);
        }
    }

    public int countFollowing(int userId) {
        String sql = "SELECT COUNT(*) FROM follows WHERE follower_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error counting following", e);
        }
    }

    public List<User> searchUsers(String query, int currentUserId) {
        String sql = """
                SELECT id, username, profile_picture_url
                FROM app_users
                WHERE username LIKE ? AND id <> ?
                ORDER BY username ASC
                """;

        List<User> results = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + query + "%");
            statement.setInt(2, currentUserId);

            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                results.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("profile_picture_url")
                ));
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Error searching users", e);
        }
    }

    public void followUser(int followerId, int followingId) {
        String sql = "INSERT IGNORE INTO follows (follower_id, following_id) VALUES (?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, followerId);
            statement.setInt(2, followingId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error following user", e);
        }
    }

    public void unfollowUser(int followerId, int followingId) {
        String sql = "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, followerId);
            statement.setInt(2, followingId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error unfollowing user", e);
        }
    }

    public boolean isFollowing(int followerId, int followingId) {
        String sql = "SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, followerId);
            statement.setInt(2, followingId);
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("Error checking follow relationship", e);
        }
    }

    public List<User> getFollowingUsers(int followerId) {
        String sql = """
                SELECT u.id, u.username, u.profile_picture_url
                FROM follows f
                JOIN app_users u ON f.following_id = u.id
                WHERE f.follower_id = ?
                ORDER BY u.username ASC
                """;

        List<User> results = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, followerId);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                results.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("profile_picture_url")
                ));
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting following list", e);
        }
    }

    public List<User> getFollowersUsers(int userId) {
        String sql = """
                SELECT u.id, u.username, u.profile_picture_url
                FROM follows f
                JOIN app_users u ON f.follower_id = u.id
                WHERE f.following_id = ?
                ORDER BY u.username ASC
                """;

        List<User> results = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                results.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("profile_picture_url")
                ));
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting followers list", e);
        }
    }

    public void createPost(int userId, String content) {
        String sql = "INSERT INTO posts (user_id, content) VALUES (?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, content);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creating post", e);
        }
    }

    public void likePost(int userId, int postId) {
        String sql = "INSERT IGNORE INTO post_likes (user_id, post_id) VALUES (?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, postId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error liking post", e);
        }
    }

    public void unlikePost(int userId, int postId) {
        String sql = "DELETE FROM post_likes WHERE user_id = ? AND post_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, postId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error unliking post", e);
        }
    }

    public void addComment(int userId, int postId, String content) {
        String sql = "INSERT INTO comments (post_id, user_id, content) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, postId);
            statement.setInt(2, userId);
            statement.setString(3, content);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error adding comment", e);
        }
    }

    public List<Comment> getCommentsByPostId(int postId) {
        String sql = """
                SELECT c.id, c.post_id, c.user_id, c.content, c.created_at,
                       u.username, u.profile_picture_url
                FROM comments c
                JOIN app_users u ON c.user_id = u.id
                WHERE c.post_id = ?
                ORDER BY c.created_at ASC
                """;

        List<Comment> comments = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, postId);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                comments.add(new Comment(
                        rs.getInt("id"),
                        rs.getInt("post_id"),
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("profile_picture_url"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at")
                ));
            }
            return comments;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting comments", e);
        }
    }

    public List<Post> getMyPosts(int profileUserId, int currentUserId) {
        String sql = buildPostsQuery("WHERE p.user_id = ? ORDER BY p.created_at DESC");
        return getPosts(sql, currentUserId, profileUserId);
    }

    public List<Post> getFeed(int userId) {
        String sql = buildPostsQuery("""
                WHERE p.user_id = ?
                   OR p.user_id IN (
                       SELECT following_id
                       FROM follows
                       WHERE follower_id = ?
                   )
                ORDER BY p.created_at DESC
                LIMIT 20
                """);

        List<Post> posts = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, userId);
            statement.setInt(3, userId);

            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                Post post = mapPost(rs);
                post.setComments(getCommentsByPostId(post.getId()));
                posts.add(post);
            }

            return posts;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting feed", e);
        }
    }

    public List<User> getSuggestedUsers(int userId) {
        String sql = """
                SELECT id, username, profile_picture_url
                FROM app_users
                WHERE id <> ?
                  AND id NOT IN (
                      SELECT following_id
                      FROM follows
                      WHERE follower_id = ?
                  )
                ORDER BY id DESC
                LIMIT 5
                """;

        List<User> results = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, userId);

            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                results.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("profile_picture_url")
                ));
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting suggested users", e);
        }
    }

    private List<Post> getPosts(String sql, int currentUserId, int profileUserId) {
        List<Post> posts = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, currentUserId);
            statement.setInt(2, profileUserId);

            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                Post post = mapPost(rs);
                post.setComments(getCommentsByPostId(post.getId()));
                posts.add(post);
            }

            return posts;
        } catch (SQLException e) {
            throw new RuntimeException("Error getting posts", e);
        }
    }

    private String buildPostsQuery(String whereClause) {
        return """
                SELECT p.id,
                       p.user_id,
                       u.username,
                       u.profile_picture_url,
                       p.content,
                       p.created_at,
                       (SELECT COUNT(*) FROM post_likes pl WHERE pl.post_id = p.id) AS likes_count,
                       (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comments_count,
                       EXISTS(
                           SELECT 1
                           FROM post_likes pl2
                           WHERE pl2.post_id = p.id AND pl2.user_id = ?
                       ) AS liked_by_current_user
                FROM posts p
                JOIN app_users u ON p.user_id = u.id
                """ + whereClause;
    }

    private Post mapPost(ResultSet rs) throws SQLException {
        return new Post(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("profile_picture_url"),
                rs.getString("content"),
                rs.getTimestamp("created_at"),
                rs.getInt("likes_count"),
                rs.getInt("comments_count"),
                rs.getBoolean("liked_by_current_user")
        );
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("profile_picture_url")
        );
    }
}