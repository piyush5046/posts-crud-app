package com.example.posts.post;

import java.util.List;

public record PostResponse(Long id, String title, String body, List<String> tags) {

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getBody(),
                post.getTags().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList());
    }
}
