package com.example.acountbook.service.impl;

import com.example.acountbook.dto.request.LoginRequest;
import com.example.acountbook.dto.request.RefreshTokenRequest;
import com.example.acountbook.dto.request.RegisterRequest;
import com.example.acountbook.dto.response.LoginResponse;
import com.example.acountbook.dto.response.UserResponse;
import com.example.acountbook.entity.User;
import com.example.acountbook.exception.AuthenticationException;
import com.example.acountbook.exception.DuplicateResourceException;
import com.example.acountbook.repository.UserRepository;
import com.example.acountbook.security.JwtTokenProvider;
import com.example.acountbook.security.UserPrincipal;
import com.example.acountbook.service.AuthService;
import com.example.acountbook.service.cache.TokenBlacklistService;
import com.example.acountbook.service.cache.UserCacheService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserCacheService userCacheService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider,
                           TokenBlacklistService tokenBlacklistService,
                           UserCacheService userCacheService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.tokenBlacklistService = tokenBlacklistService;
        this.userCacheService = userCacheService;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        User user = new User(request.getUsername(), request.getEmail(),
                passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user = userRepository.save(user);

        return toUserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password");
        }

        UserPrincipal principal = new UserPrincipal(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);
        long expiresIn = 1800; // 30 min in seconds

        return new LoginResponse(accessToken, refreshToken, expiresIn);
    }

    @Override
    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new AuthenticationException("Invalid or expired refresh token");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new AuthenticationException("Not a refresh token");
        }

        String jti = jwtTokenProvider.getJtiFromToken(refreshToken);
        if (tokenBlacklistService.isBlacklisted(jti)) {
            throw new AuthenticationException("Refresh token has been revoked");
        }

        // Blacklist old refresh token
        long remainingTtl = jwtTokenProvider.getRemainingTtlMs(refreshToken);
        tokenBlacklistService.blacklistToken(jti, remainingTtl);

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException("User not found"));

        UserPrincipal principal = new UserPrincipal(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(principal);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(principal);

        return new LoginResponse(newAccessToken, newRefreshToken, 1800);
    }

    @Override
    public void logout(String accessToken) {
        if (jwtTokenProvider.validateToken(accessToken)) {
            String jti = jwtTokenProvider.getJtiFromToken(accessToken);
            long remainingTtl = jwtTokenProvider.getRemainingTtlMs(accessToken);
            tokenBlacklistService.blacklistToken(jti, remainingTtl);
        }
    }

    private UserResponse toUserResponse(User user) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setEmail(user.getEmail());
        resp.setNickname(user.getNickname());
        resp.setAvatarUrl(user.getAvatarUrl());
        resp.setCreatedAt(user.getCreatedAt());
        return resp;
    }
}
