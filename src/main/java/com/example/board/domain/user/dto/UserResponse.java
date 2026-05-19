package com.example.board.domain.user.dto;

import com.example.board.domain.user.Role;
import com.example.board.domain.user.User;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String nickname,
        Role role,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
