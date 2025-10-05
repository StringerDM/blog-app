package ru.synergy.blogapp.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
        String title,

        @NotBlank(message = "Content is required")
        @Size(min = 3, message = "Content must be at least 3 characters long")
        String content,

        String visibility,

        java.util.List<String> tags
) {
}
