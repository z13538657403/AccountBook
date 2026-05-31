package com.example.acountbook.service;

import com.example.acountbook.dto.request.LoginRequest;
import com.example.acountbook.dto.request.RefreshTokenRequest;
import com.example.acountbook.dto.request.RegisterRequest;
import com.example.acountbook.dto.response.LoginResponse;
import com.example.acountbook.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(RefreshTokenRequest request);

    void logout(String accessToken);
}
