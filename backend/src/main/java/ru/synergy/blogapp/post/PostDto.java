package ru.synergy.blogapp.post;

import java.time.OffsetDateTime;

public record PostDto(
        Long id,
        String title,
        String content,
        PostVisibility visibility,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long authorId,
        String authorUsername,
        java.util.List<String> tags
) {
}
