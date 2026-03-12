package com.example.Social_media.response;

public class UserProfileResponse {
    private boolean success;
    private String username;
    private String profilePictureUrl;
    private int postsCount;
    private int followersCount;
    private int followingCount;
    private boolean following;

    public UserProfileResponse() {
    }

    public UserProfileResponse(boolean success, String username, String profilePictureUrl,
                               int postsCount, int followersCount, int followingCount, boolean following) {
        this.success = success;
        this.username = username;
        this.profilePictureUrl = profilePictureUrl;
        this.postsCount = postsCount;
        this.followersCount = followersCount;
        this.followingCount = followingCount;
        this.following = following;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public int getPostsCount() {
        return postsCount;
    }

    public void setPostsCount(int postsCount) {
        this.postsCount = postsCount;
    }

    public int getFollowersCount() {
        return followersCount;
    }

    public void setFollowersCount(int followersCount) {
        this.followersCount = followersCount;
    }

    public int getFollowingCount() {
        return followingCount;
    }

    public void setFollowingCount(int followingCount) {
        this.followingCount = followingCount;
    }

    public boolean isFollowing() {
        return following;
    }

    public void setFollowing(boolean following) {
        this.following = following;
    }
}