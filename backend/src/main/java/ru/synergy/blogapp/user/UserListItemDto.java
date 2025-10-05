package ru.synergy.blogapp.user;

public record UserListItemDto(
        Long id,
        String username,
        String email,
        boolean subscribed
) {
}
