package com.example.Social_media.response;

public class LoginResponse extends BaseResponse {
    private int userId;
    private String username;
    private String profilePictureUrl;

    public LoginResponse() {
    }

    public LoginResponse(boolean success, String errorMessage,
                         int userId, String username, String profilePictureUrl) {
        super(success, errorMessage);
        this.userId = userId;
        this.username = username;
        this.profilePictureUrl = profilePictureUrl;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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
}