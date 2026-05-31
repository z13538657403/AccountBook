package com.example.acountbook.service.impl;

import com.example.acountbook.dto.request.ChangePasswordRequest;
import com.example.acountbook.dto.request.UserUpdateRequest;
import com.example.acountbook.dto.response.UserResponse;
import com.example.acountbook.entity.User;
import com.example.acountbook.exception.AuthenticationException;
import com.example.acountbook.exception.ResourceNotFoundException;
import com.example.acountbook.repository.RecordRepository;
import com.example.acountbook.repository.UserRepository;
import com.example.acountbook.service.UserService;
import com.example.acountbook.service.cache.UserCacheService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserCacheService userCacheService;

    public UserServiceImpl(UserRepository userRepository, RecordRepository recordRepository,
                           PasswordEncoder passwordEncoder, UserCacheService userCacheService) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.passwordEncoder = passwordEncoder;
        this.userCacheService = userCacheService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        return userCacheService.get(userId)
                .orElseGet(() -> {
                    User user = findUser(userId);
                    UserResponse resp = toUserResponse(user);
                    userCacheService.put(userId, resp);
                    return resp;
                });
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UserUpdateRequest request) {
        User user = findUser(userId);
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        user = userRepository.save(user);
        userCacheService.evict(userId);

        UserResponse resp = toUserResponse(user);
        userCacheService.put(userId, resp);
        return resp;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteAccount(Long userId) {
        recordRepository.deleteAllByUserId(userId);
        userRepository.deleteById(userId);
        userCacheService.evict(userId);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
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
