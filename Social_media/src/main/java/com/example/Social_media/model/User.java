package com.example.Social_media.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String profilePictureUrl;

    public User(int id, String username, String password, String profilePictureUrl) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.profilePictureUrl = profilePictureUrl;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }
}