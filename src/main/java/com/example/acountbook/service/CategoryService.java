package com.example.acountbook.service;

import com.example.acountbook.dto.request.CategoryCreateRequest;
import com.example.acountbook.dto.request.CategoryUpdateRequest;
import com.example.acountbook.dto.response.CategoryResponse;
import com.example.acountbook.enums.CategoryType;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> getAll(Long userId, CategoryType type);

    CategoryResponse getById(Long id);

    CategoryResponse create(Long userId, CategoryCreateRequest request);

    CategoryResponse update(Long userId, Long id, CategoryUpdateRequest request);

    void delete(Long userId, Long id);
}
