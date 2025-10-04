package ru.synergy.blogapp.user;

import java.time.OffsetDateTime;

public record UserDto(
        Long id,
        String username,
        String email,
        String bio,
        String avatarUrl,
        OffsetDateTime createdAt
) {
}
