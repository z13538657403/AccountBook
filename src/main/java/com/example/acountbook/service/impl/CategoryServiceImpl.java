package com.example.acountbook.service.impl;

import com.example.acountbook.dto.request.CategoryCreateRequest;
import com.example.acountbook.dto.request.CategoryUpdateRequest;
import com.example.acountbook.dto.response.CategoryResponse;
import com.example.acountbook.entity.Category;
import com.example.acountbook.entity.User;
import com.example.acountbook.enums.CategoryType;
import com.example.acountbook.exception.BadRequestException;
import com.example.acountbook.exception.ResourceNotFoundException;
import com.example.acountbook.repository.CategoryRepository;
import com.example.acountbook.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll(Long userId, CategoryType type) {
        List<Category> categories;
        if (type != null) {
            categories = categoryRepository.findAllAccessibleByUserAndType(userId, type);
        } else {
            categories = categoryRepository.findAllAccessibleByUser(userId);
        }
        return categories.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse create(Long userId, CategoryCreateRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setType(CategoryType.valueOf(request.getType()));
        category.setIcon(request.getIcon());
        category.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        category.setIsDefault(false);

        User user = new User();
        user.setId(userId);
        category.setUser(user);

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new BadRequestException("Parent category not found"));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long userId, Long id, CategoryUpdateRequest request) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        if (category.getIsDefault()) {
            throw new BadRequestException("Cannot modify system default categories");
        }

        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new BadRequestException("Parent category not found"));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        return toResponse(category);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        if (category.getIsDefault()) {
            throw new BadRequestException("Cannot delete system default categories");
        }

        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        CategoryResponse resp = new CategoryResponse();
        resp.setId(category.getId());
        resp.setName(category.getName());
        resp.setType(category.getType());
        resp.setIcon(category.getIcon());
        resp.setSortOrder(category.getSortOrder());
        resp.setIsDefault(category.getIsDefault());
        if (category.getParent() != null) {
            resp.setParentId(category.getParent().getId());
            resp.setParentName(category.getParent().getName());
        }
        return resp;
    }
}
