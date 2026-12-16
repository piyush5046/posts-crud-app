package com.example.posts.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PostRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank String body,
        @Size(max = 10) List<@NotBlank @Size(max = 30) String> tags
) {}