package com.example.acountbook.controller;

import com.example.acountbook.dto.request.ChangePasswordRequest;
import com.example.acountbook.dto.request.UserUpdateRequest;
import com.example.acountbook.dto.response.ApiResponse;
import com.example.acountbook.dto.response.UserResponse;
import com.example.acountbook.security.SecurityUtils;
import com.example.acountbook.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User profile management APIs")
@SecurityRequirement(name = "Bearer")
public class UserController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    public UserController(UserService userService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(securityUtils.getCurrentUserId())));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.updateProfile(securityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Change password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(securityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Delete own account")
    public ResponseEntity<ApiResponse<Void>> deleteAccount() {
        userService.deleteAccount(securityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully", null));
    }
}
