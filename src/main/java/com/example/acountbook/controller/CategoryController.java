package com.example.acountbook.controller;

import com.example.acountbook.dto.request.CategoryCreateRequest;
import com.example.acountbook.dto.request.CategoryUpdateRequest;
import com.example.acountbook.dto.response.ApiResponse;
import com.example.acountbook.dto.response.CategoryResponse;
import com.example.acountbook.enums.CategoryType;
import com.example.acountbook.security.SecurityUtils;
import com.example.acountbook.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "Category management APIs")
@SecurityRequirement(name = "Bearer")
public class CategoryController {

    private final CategoryService categoryService;
    private final SecurityUtils securityUtils;

    public CategoryController(CategoryService categoryService, SecurityUtils securityUtils) {
        this.categoryService = categoryService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @Operation(summary = "List all accessible categories (system defaults + user's custom)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAll(
            @RequestParam(required = false) CategoryType type) {
        return ResponseEntity.ok(ApiResponse.success(
                categoryService.getAll(securityUtils.getCurrentUserId(), type)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a custom category")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(categoryService.create(securityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a custom category")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id, @Valid @RequestBody CategoryUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                categoryService.update(securityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a custom category")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }
}
