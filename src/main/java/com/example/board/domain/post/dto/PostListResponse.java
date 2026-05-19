package com.example.board.domain.post.dto;

import com.example.board.domain.post.Post;

import java.time.LocalDateTime;

public record PostListResponse(
        Long id,
        String title,
        String authorNickname,
        LocalDateTime createdAt
)
{
    public static PostListResponse from(Post post)
    {
        return new PostListResponse(
                post.getId(),
                post.getTitle(),
                post.getAuthor().getNickname(),
                post.getCreatedAt()
        );
    }
}
