package com.example.acountbook.service;

import com.example.acountbook.dto.request.ChangePasswordRequest;
import com.example.acountbook.dto.request.UserUpdateRequest;
import com.example.acountbook.dto.response.UserResponse;

public interface UserService {

    UserResponse getProfile(Long userId);

    UserResponse updateProfile(Long userId, UserUpdateRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    void deleteAccount(Long userId);
}
