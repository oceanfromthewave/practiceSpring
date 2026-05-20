package com.example.board.domain.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("회원가입 성공 - 201 Created와 사용자 정보 반환")
    void signup_success() throws Exception
    {
        // given
        Map<String, String> request = Map.of(
                "username", "testuser",
                "password", "password123",
                "nickname", "테스터"
        );

        // when & then
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.nickname").value("테스터"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("회원가입 실패 - 중복 아이디는 409 Conflict")
    void signup_duplicate() throws Exception
    {
        // given - 먼저 가입
        signup("dupuser", "password123", "중복테스트");

        // when & then - 같은 아이디로 또 가입
        Map<String, String> request = Map.of(
                "username", "dupuser",
                "password", "password123",
                "nickname", "중복테스트"
        );
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("회원가입 실패 - 검증 위반은 400 Bad Request")
    void signup_validation_fail() throws Exception
    {
        // given - 너무 짧은 아이디/비밀번호, 빈 닉네임
        Map<String, String> request = Map.of(
                "username", "ab",
                "password", "123",
                "nickname", ""
        );

        // when & then
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    @DisplayName("로그인 성공 - JWT 토큰 발급")
    void login_success() throws Exception
    {
        // given - 회원가입 먼저
        signup("loginuser", "password123", "로그인테스트");

        // when & then - 로그인
        Map<String, String> request = Map.of(
                "username", "loginuser",
                "password", "password123"
        );
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").exists());
    }

    @Test
    @DisplayName("로그인 실패 - 틀린 비밀번호는 401 Unauthorized")
    void login_wrong_password() throws Exception
    {
        // given - 회원가입
        signup("wrongpwuser", "password123", "비번틀림");

        // when & then - 틀린 비밀번호로 로그인
        Map<String, String> request = Map.of(
                "username", "wrongpwuser",
                "password", "wrongpassword"
        );
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    private void signup(String username, String password, String nickname) throws Exception
    {
        Map<String, String> request = Map.of(
                "username", username,
                "password", password,
                "nickname", nickname
        );
        mockMvc.perform(post("/api/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

}

