package com.example.Social_media.service;

import com.example.Social_media.repository.AppUserRepository;
import com.example.Social_media.model.Post;
import com.example.Social_media.model.User;
import com.example.Social_media.response.UserProfileResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final AppUserRepository repository;

    public UserService(AppUserRepository repository) {
        this.repository = repository;
    }

    public boolean isUsernameExists(String username) {
        return repository.existsByUsername(username);
    }

    public void registerUser(String username, String password) {
        repository.saveUser(username, password);
    }

    public User login(String username, String password) {
        return repository.findByUsernameAndPassword(username, password);
    }

    public void updateProfilePicture(int userId, String url) {
        repository.updateProfilePicture(userId, url);
    }

    public UserProfileResponse getFullUserProfile(int targetUserId, int currentUserId) {
        User user = repository.findUserById(targetUserId);

        if (user == null) {
            return new UserProfileResponse(false, null, null, 0, 0, 0, false);
        }

        return new UserProfileResponse(
                true,
                user.getUsername(),
                user.getProfilePictureUrl(),
                repository.countPosts(targetUserId),
                repository.countFollowers(targetUserId),
                repository.countFollowing(targetUserId),
                repository.isFollowing(currentUserId, targetUserId)
        );
    }

    public List<User> searchUsers(String query, int currentUserId) {
        return repository.searchUsers(query, currentUserId);
    }

    public void followUser(int followerId, int followingId) {
        repository.followUser(followerId, followingId);
    }

    public void unfollowUser(int followerId, int followingId) {
        repository.unfollowUser(followerId, followingId);
    }

    public List<User> getFollowingUsers(int userId) {
        return repository.getFollowingUsers(userId);
    }

    public List<User> getFollowersUsers(int userId) {
        return repository.getFollowersUsers(userId);
    }

    public void createPost(int userId, String content) {
        repository.createPost(userId, content);
    }

    public List<Post> getMyPosts(int profileUserId, int currentUserId) {
        return repository.getMyPosts(profileUserId, currentUserId);
    }

    public List<Post> getFeed(int userId) {
        return repository.getFeed(userId);
    }

    public List<User> getSuggestedUsers(int userId) {
        return repository.getSuggestedUsers(userId);
    }

    public void likePost(int userId, int postId) {
        repository.likePost(userId, postId);
    }

    public void unlikePost(int userId, int postId) {
        repository.unlikePost(userId, postId);
    }

    public void addComment(int userId, int postId, String content) {
        repository.addComment(userId, postId, content);
    }
}