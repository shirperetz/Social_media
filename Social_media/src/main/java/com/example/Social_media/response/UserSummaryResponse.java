package com.example.Social_media.response;

public class UserSummaryResponse {
    private int id;
    private String username;
    private String profilePictureUrl;
    private boolean following;

    public UserSummaryResponse() {
    }

    public UserSummaryResponse(int id, String username, String profilePictureUrl, boolean following) {
        this.id = id;
        this.username = username;
        this.profilePictureUrl = profilePictureUrl;
        this.following = following;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public boolean isFollowing() {
        return following;
    }

    public void setFollowing(boolean following) {
        this.following = following;
    }
}