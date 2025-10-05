package ru.synergy.blogapp.post;

import java.time.OffsetDateTime;

public record CommentDto(
        Long id,
        Long postId,
        Long authorId,
        String authorUsername,
        String content,
        OffsetDateTime createdAt
) {
}
