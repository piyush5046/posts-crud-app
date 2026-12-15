package com.example.posts.post;

import java.util.List;

public record PostPageResponse(
        List<PostResponse> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {
}
