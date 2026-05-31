package com.example.acountbook.service;

import com.example.acountbook.dto.request.RecordCreateRequest;
import com.example.acountbook.dto.request.RecordUpdateRequest;
import com.example.acountbook.dto.response.*;
import com.example.acountbook.enums.CategoryType;
import org.springframework.data.domain.Pageable;

public interface RecordService {

    RecordResponse create(Long userId, RecordCreateRequest request);

    RecordResponse getById(Long userId, Long id);

    PagedResponse<RecordResponse> getAll(Long userId, Integer year, Integer month,
                                         CategoryType type, Long categoryId, Pageable pageable);

    RecordResponse update(Long userId, Long id, RecordUpdateRequest request);

    void delete(Long userId, Long id);

    MonthlySummaryResponse monthlySummary(Long userId, int year, int month);

    YearlySummaryResponse yearlySummary(Long userId, int year);

    CategoryBreakdownResponse categoryBreakdown(Long userId, int year, int month, CategoryType type);
}
