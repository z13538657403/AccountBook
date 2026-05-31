package com.example.acountbook.controller;

import com.example.acountbook.dto.request.RecordCreateRequest;
import com.example.acountbook.dto.request.RecordUpdateRequest;
import com.example.acountbook.dto.response.*;
import com.example.acountbook.enums.CategoryType;
import com.example.acountbook.security.SecurityUtils;
import com.example.acountbook.service.RecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/records")
@Tag(name = "Records", description = "Bookkeeping record management and statistics APIs")
@SecurityRequirement(name = "Bearer")
public class RecordController {

    private final RecordService recordService;
    private final SecurityUtils securityUtils;

    public RecordController(RecordService recordService, SecurityUtils securityUtils) {
        this.recordService = recordService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @Operation(summary = "Create a new record")
    public ResponseEntity<ApiResponse<RecordResponse>> create(
            @Valid @RequestBody RecordCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(recordService.create(securityUtils.getCurrentUserId(), request)));
    }

    @GetMapping
    @Operation(summary = "Query records with filtering and pagination")
    public ResponseEntity<ApiResponse<PagedResponse<RecordResponse>>> getAll(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) CategoryType type,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                recordService.getAll(securityUtils.getCurrentUserId(), year, month, type, categoryId, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get record by ID")
    public ResponseEntity<ApiResponse<RecordResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                recordService.getById(securityUtils.getCurrentUserId(), id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a record")
    public ResponseEntity<ApiResponse<RecordResponse>> update(
            @PathVariable Long id, @Valid @RequestBody RecordUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                recordService.update(securityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a record")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        recordService.delete(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success("Record deleted", null));
    }

    @GetMapping("/summary/monthly")
    @Operation(summary = "Get monthly income/expense summary")
    public ResponseEntity<ApiResponse<MonthlySummaryResponse>> monthlySummary(
            @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.success(
                recordService.monthlySummary(securityUtils.getCurrentUserId(), year, month)));
    }

    @GetMapping("/summary/yearly")
    @Operation(summary = "Get yearly income/expense summary with monthly breakdown")
    public ResponseEntity<ApiResponse<YearlySummaryResponse>> yearlySummary(
            @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.success(
                recordService.yearlySummary(securityUtils.getCurrentUserId(), year)));
    }

    @GetMapping("/summary/category-breakdown")
    @Operation(summary = "Get category breakdown for a given month")
    public ResponseEntity<ApiResponse<CategoryBreakdownResponse>> categoryBreakdown(
            @RequestParam int year, @RequestParam int month, @RequestParam CategoryType type) {
        return ResponseEntity.ok(ApiResponse.success(
                recordService.categoryBreakdown(securityUtils.getCurrentUserId(), year, month, type)));
    }
}
