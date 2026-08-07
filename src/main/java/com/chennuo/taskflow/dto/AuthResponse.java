package com.chennuo.taskflow.dto;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String username,
        String displayName
) {
}
