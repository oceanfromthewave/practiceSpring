package com.example.board.domain.user;

import com.example.board.domain.user.dto.*;
import com.example.board.global.exception.DuplicateUsernameException;
import com.example.board.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService
{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public UserResponse signup(SignupRequest request)
    {
        if(userRepository.existsByUsername(request.username()))
        {
            throw new DuplicateUsernameException(request.username());
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .role(Role.USER)
                .build();

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }

    public LoginResponse login(LoginRequest request)
    {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(LoginFailedException::new);

        if(!passwordEncoder.matches(request.password(), user.getPassword()))
        {
            throw new LoginFailedException();
        }

        String token = jwtTokenProvider.createToken(user.getUsername());
        return LoginResponse.bearer(token);
    }
}