package ru.synergy.blogapp.post;

import java.util.List;

public record PublicPostsSliceDto(
        int page,
        int size,
        boolean hasMore,
        List<PostDto> posts
) {
}
