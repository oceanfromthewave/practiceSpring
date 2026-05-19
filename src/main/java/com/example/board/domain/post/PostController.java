package com.example.board.domain.post;

import com.example.board.domain.post.dto.PostCreateRequest;
import com.example.board.domain.post.dto.PostDetailResponse;
import com.example.board.domain.post.dto.PostListResponse;
import com.example.board.domain.post.dto.PostUpdateRequest;
import com.example.board.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController
{

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostDetailResponse> create(
            @Valid @RequestBody PostCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    )
    {
        PostDetailResponse response = postService.create(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDetailResponse> findOne(@PathVariable Long id)
    {
        return ResponseEntity.ok(postService.findOne(id));
    }

    @GetMapping
    public ResponseEntity<Page<PostListResponse>> findAll(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    )
    {
        return ResponseEntity.ok(postService.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDetailResponse> update(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PostUpdateRequest request
    )
    {
        return ResponseEntity.ok(postService.update(id, userDetails.getUsername(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    )
    {
        postService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}