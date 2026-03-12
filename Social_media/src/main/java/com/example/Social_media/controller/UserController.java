package com.example.Social_media.controller;


import com.example.Social_media.model.Post;
import com.example.Social_media.model.User;
import com.example.Social_media.response.*;
import com.example.Social_media.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public BaseResponse register(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return new BaseResponse(false, "Username is required");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return new BaseResponse(false, "Password is required");
        }

        if (userService.isUsernameExists(request.getUsername().trim())) {
            return new BaseResponse(false, "Username already exists");
        }

        userService.registerUser(request.getUsername().trim(), request.getPassword().trim());
        return new BaseResponse(true, null);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return new LoginResponse(false, "Username and password are required", -1, null, null);
        }

        User user = userService.login(request.getUsername().trim(), request.getPassword().trim());

        if (user == null) {
            return new LoginResponse(false, "Invalid username or password", -1, null, null);
        }

        return new LoginResponse(
                true,
                null,
                user.getId(),
                user.getUsername(),
                user.getProfilePictureUrl()
        );
    }

    @PutMapping("/{userId}/profile-picture")
    public BaseResponse updateProfilePicture(@PathVariable int userId,
                                             @RequestBody UpdatePictureUrlRequest request) {
        if (request.getUrl() == null || request.getUrl().trim().isEmpty()) {
            return new BaseResponse(false, "Profile picture URL is required");
        }

        userService.updateProfilePicture(userId, request.getUrl().trim());
        return new BaseResponse(true, null);
    }

    @PostMapping("/get-profile")
    public UserProfileResponse getProfile(@RequestBody ProfileRequest request) {
        return userService.getFullUserProfile(request.getUserId(), request.getCurrentUserId());
    }

    @PostMapping("/search")
    public List<UserSummaryResponse> searchUsers(@RequestBody SearchUsersRequest request) {
        String query = request.getQuery() == null ? "" : request.getQuery().trim();

        List<User> users = userService.searchUsers(query, request.getCurrentUserId());
        List<UserSummaryResponse> response = new ArrayList<>();

        for (User user : users) {
            boolean isFollowing = userService
                    .getFullUserProfile(user.getId(), request.getCurrentUserId())
                    .isFollowing();

            response.add(new UserSummaryResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getProfilePictureUrl(),
                    isFollowing
            ));
        }

        return response;
    }

    @PostMapping("/follow")
    public BaseResponse followUser(@RequestBody FollowRequest request) {
        if (request.getFollowerId() == request.getFollowingId()) {
            return new BaseResponse(false, "You cannot follow yourself");
        }

        userService.followUser(request.getFollowerId(), request.getFollowingId());
        return new BaseResponse(true, null);
    }

    @PostMapping("/unfollow")
    public BaseResponse unfollowUser(@RequestBody FollowRequest request) {
        if (request.getFollowerId() == request.getFollowingId()) {
            return new BaseResponse(false, "You cannot unfollow yourself");
        }

        userService.unfollowUser(request.getFollowerId(), request.getFollowingId());
        return new BaseResponse(true, null);
    }

    @GetMapping("/{userId}/following")
    public List<UserSummaryResponse> getFollowing(@PathVariable int userId) {
        List<User> users = userService.getFollowingUsers(userId);
        List<UserSummaryResponse> response = new ArrayList<>();

        for (User user : users) {
            response.add(new UserSummaryResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getProfilePictureUrl(),
                    true
            ));
        }

        return response;
    }

    @GetMapping("/{userId}/followers")
    public List<UserSummaryResponse> getFollowers(@PathVariable int userId) {
        List<User> users = userService.getFollowersUsers(userId);
        List<UserSummaryResponse> response = new ArrayList<>();

        for (User user : users) {
            response.add(new UserSummaryResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getProfilePictureUrl(),
                    false
            ));
        }

        return response;
    }

    @PostMapping("/posts")
    public BaseResponse createPost(@RequestBody CreatePostRequest request) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return new BaseResponse(false, "Post content cannot be empty");
        }

        userService.createPost(request.getUserId(), request.getContent().trim());
        return new BaseResponse(true, null);
    }

    @GetMapping("/{profileUserId}/posts")
    public List<Post> getUserPosts(@PathVariable int profileUserId,
                                   @RequestParam int currentUserId) {
        return userService.getMyPosts(profileUserId, currentUserId);
    }

    @GetMapping("/{userId}/feed")
    public List<Post> getFeed(@PathVariable int userId) {
        return userService.getFeed(userId);
    }

    @GetMapping("/{userId}/suggested")
    public List<UserSummaryResponse> getSuggestedUsers(@PathVariable int userId) {
        List<User> users = userService.getSuggestedUsers(userId);
        List<UserSummaryResponse> response = new ArrayList<>();

        for (User user : users) {
            response.add(new UserSummaryResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getProfilePictureUrl(),
                    false
            ));
        }

        return response;
    }

    @PostMapping("/posts/like")
    public BaseResponse likePost(@RequestBody LikePostRequest request) {
        userService.likePost(request.getUserId(), request.getPostId());
        return new BaseResponse(true, null);
    }

    @PostMapping("/posts/unlike")
    public BaseResponse unlikePost(@RequestBody LikePostRequest request) {
        userService.unlikePost(request.getUserId(), request.getPostId());
        return new BaseResponse(true, null);
    }

    @PostMapping("/posts/comment")
    public BaseResponse commentPost(@RequestBody CommentRequest request) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return new BaseResponse(false, "Comment cannot be empty");
        }

        userService.addComment(
                request.getUserId(),
                request.getPostId(),
                request.getContent().trim()
        );

        return new BaseResponse(true, null);
    }
}