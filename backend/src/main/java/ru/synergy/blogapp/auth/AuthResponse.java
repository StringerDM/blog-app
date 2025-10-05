package ru.synergy.blogapp.auth;

import ru.synergy.blogapp.user.UserDto;

public record AuthResponse(UserDto user) {
}
