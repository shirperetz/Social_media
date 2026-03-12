package com.example.Social_media.response;

public class SearchUsersRequest {
    private int currentUserId;
    private String query;

    public SearchUsersRequest() {
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}