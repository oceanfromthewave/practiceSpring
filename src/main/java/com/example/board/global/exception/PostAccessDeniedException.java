package com.example.board.global.exception;

public class PostAccessDeniedException extends RuntimeException
{
    public PostAccessDeniedException(Long postId)
    {
        super("게시글에 대한 권한이 없습니다: " + postId);
    }
}
