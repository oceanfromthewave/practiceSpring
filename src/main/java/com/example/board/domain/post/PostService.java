package com.example.board.domain.post;

import com.example.board.domain.post.dto.PostCreateRequest;
import com.example.board.domain.post.dto.PostDetailResponse;
import com.example.board.domain.post.dto.PostListResponse;
import com.example.board.domain.post.dto.PostUpdateRequest;
import com.example.board.domain.user.User;
import com.example.board.domain.user.UserRepository;
import com.example.board.global.exception.PostAccessDeniedException;
import com.example.board.global.exception.PostNotFoundException;
import com.example.board.global.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService
{

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public PostDetailResponse create(PostCreateRequest request, String authUsername)
    {
        User author = userRepository.findByUsername(authUsername)
                .orElseThrow(() -> new UserNotFoundException(authUsername));

        Post post = Post.builder()
                .title(request.title())
                .content(request.content())
                .author(author)
                .build();

        Post saved = postRepository.save(post);
        return PostDetailResponse.from(saved);
    }

    public PostDetailResponse findOne(Long id)
    {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));
        return PostDetailResponse.from(post);
    }

    public Page<PostListResponse> findAll(Pageable pageable)
    {
        return postRepository.findAll(pageable)
                .map(PostListResponse::from);
    }

    @Transactional
    public PostDetailResponse update(Long id, String requesterUsername, PostUpdateRequest
            request)
    {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));

        if(!post.getAuthor().getUsername().equals(requesterUsername))
        {
            throw new PostAccessDeniedException(id);
        }

        post.update(request.title(), request.content());
        return PostDetailResponse.from(post);
    }

    @Transactional
    public void delete(Long id, String requesterUsername)
    {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));

        if(!post.getAuthor().getUsername().equals(requesterUsername))
        {
            throw new PostAccessDeniedException(id);
        }

        postRepository.delete(post);
    }
}