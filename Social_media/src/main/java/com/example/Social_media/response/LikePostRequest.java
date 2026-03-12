package com.example.Social_media.response;

public class LikePostRequest {
    private int userId;
    private int postId;

    public LikePostRequest() {
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }
}