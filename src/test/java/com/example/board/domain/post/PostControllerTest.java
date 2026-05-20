package com.example.board.domain.post;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PostControllerTest
{

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("게시글 작성 실패 - 인증 없으면 403")
    void create_without_token() throws Exception
    {
        Map<String, String> request = Map.of(
                "title", "제목",
                "content", "내용"
        );
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("게시글 작성 성공 - 토큰으로 인증하면 201")
    void create_with_token() throws Exception
    {
        // given
        signup("writer", "password123", "작성자");
        String token = getToken("writer", "password123");
        Map<String, String> request = Map.of(
                "title", "JWT로 작성한 글",
                "content", "토큰 인증 통과"
        );

        // when & then
        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("JWT로 작성한 글"))
                .andExpect(jsonPath("$.authorUsername").value("writer"));
    }

    @Test
    @DisplayName("게시글 목록 조회 - 인증 없이도 200")
    void list_without_token() throws Exception
    {
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    @DisplayName("게시글 수정 실패 - 타인의 글은 403")
    void update_others_post() throws Exception
    {
        // given - writer가 글 작성
        signup("writer", "password123", "작성자");
        String writerToken = getToken("writer", "password123");
        Long postId = createPost(writerToken, "원본 제목", "원본 내용");

        // given - 다른 사용자(attacker)
        signup("attacker", "password123", "침입자");
        String attackerToken = getToken("attacker", "password123");

        // when & then - attacker가 writer의 글을 수정 시도
        Map<String, String> request = Map.of(
                "title", "탈취된 제목",
                "content", "탈취된 내용"
        );
        mockMvc.perform(put("/api/posts/" + postId)
                        .header("Authorization", "Bearer " + attackerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ===== 헬퍼 메서드 =====

    private void signup(String username, String password, String nickname) throws Exception
    {
        Map<String, String> request = Map.of(
                "username", username, "password", password, "nickname", nickname
        );
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    private String getToken(String username, String password) throws Exception
    {
        Map<String, String> request = Map.of("username", username, "password", password);
        String response = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("accessToken").asText();
    }

    private Long createPost(String token, String title, String content) throws Exception
    {
        Map<String, String> request = Map.of("title", title, "content", content);
        String response = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }
}
