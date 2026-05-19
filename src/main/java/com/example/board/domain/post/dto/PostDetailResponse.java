package com.example.board.domain.post.dto;

import com.example.board.domain.post.Post;

import java.time.LocalDateTime;

public record PostDetailResponse(
        Long id,
        String title,
        String content,
        String authorUsername,
        String authorNickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
)
{
    public static PostDetailResponse from(Post post)
    {
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getUsername(),
                post.getAuthor().getNickname(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
