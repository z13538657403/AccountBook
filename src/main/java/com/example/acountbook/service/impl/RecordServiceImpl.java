package com.example.acountbook.service.impl;

import com.example.acountbook.dto.request.RecordCreateRequest;
import com.example.acountbook.dto.request.RecordUpdateRequest;
import com.example.acountbook.dto.response.*;
import com.example.acountbook.entity.Category;
import com.example.acountbook.entity.Record;
import com.example.acountbook.entity.User;
import com.example.acountbook.enums.CategoryType;
import com.example.acountbook.exception.BadRequestException;
import com.example.acountbook.exception.ResourceNotFoundException;
import com.example.acountbook.repository.CategoryRepository;
import com.example.acountbook.repository.RecordRepository;
import com.example.acountbook.service.RecordService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecordServiceImpl implements RecordService {

    private final RecordRepository recordRepository;
    private final CategoryRepository categoryRepository;

    public RecordServiceImpl(RecordRepository recordRepository, CategoryRepository categoryRepository) {
        this.recordRepository = recordRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public RecordResponse create(Long userId, RecordCreateRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new BadRequestException("Category not found"));

        CategoryType type = CategoryType.valueOf(request.getType());
        if (category.getType() != type) {
            throw new BadRequestException("Category type does not match record type");
        }

        Record record = new Record();
        record.setUser(ref(User.class, userId));
        record.setCategory(category);
        record.setType(type);
        record.setAmount(request.getAmount());
        record.setDescription(request.getDescription());
        record.setRecordDate(request.getRecordDate() != null ? request.getRecordDate() : LocalDate.now());

        record = recordRepository.save(record);
        return toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public RecordResponse getById(Long userId, Long id) {
        Record record = recordRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Record", id));
        return toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RecordResponse> getAll(Long userId, Integer year, Integer month,
                                                 CategoryType type, Long categoryId, Pageable pageable) {
        LocalDate startDate = null;
        LocalDate endDate = null;

        if (year != null && month != null) {
            startDate = LocalDate.of(year, month, 1);
            endDate = YearMonth.of(year, month).atEndOfMonth();
        } else if (year != null) {
            startDate = LocalDate.of(year, 1, 1);
            endDate = LocalDate.of(year, 12, 31);
        }

        Page<Record> page = recordRepository.findFiltered(
                userId, type, categoryId, startDate, endDate, pageable);

        List<RecordResponse> content = page.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public RecordResponse update(Long userId, Long id, RecordUpdateRequest request) {
        Record record = recordRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Record", id));

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new BadRequestException("Category not found"));
            record.setCategory(category);
        }

        if (request.getType() != null) {
            CategoryType type = CategoryType.valueOf(request.getType());
            if (record.getCategory().getType() != type) {
                throw new BadRequestException("Category type does not match record type");
            }
            record.setType(type);
        }

        if (request.getAmount() != null) {
            record.setAmount(request.getAmount());
        }
        if (request.getDescription() != null) {
            record.setDescription(request.getDescription());
        }
        if (request.getRecordDate() != null) {
            record.setRecordDate(request.getRecordDate());
        }

        record = recordRepository.save(record);
        return toResponse(record);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        Record record = recordRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Record", id));
        recordRepository.delete(record);
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlySummaryResponse monthlySummary(Long userId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        List<Object[]> result = recordRepository.sumByTypeInDateRange(
                userId, ym.atDay(1), ym.atEndOfMonth());

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        if (!result.isEmpty() && result.get(0) != null) {
            income = (BigDecimal) result.get(0)[0];
            expense = (BigDecimal) result.get(0)[1];
        }

        return new MonthlySummaryResponse(year, month, income, expense);
    }

    @Override
    @Transactional(readOnly = true)
    public YearlySummaryResponse yearlySummary(Long userId, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        List<Object[]> results = recordRepository.monthlySummaryByYear(
                userId, startDate, endDate);

        // Build map of month -> {income, expense}
        BigDecimal[] incomes = new BigDecimal[13];
        BigDecimal[] expenses = new BigDecimal[13];
        for (int i = 1; i <= 12; i++) {
            incomes[i] = BigDecimal.ZERO;
            expenses[i] = BigDecimal.ZERO;
        }

        for (Object[] row : results) {
            String monthStr = (String) row[0]; // "YYYY-MM"
            int m = Integer.parseInt(monthStr.substring(5));
            incomes[m] = (BigDecimal) row[1];
            expenses[m] = (BigDecimal) row[2];
        }

        List<MonthlySummaryResponse> months = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            months.add(new MonthlySummaryResponse(year, i, incomes[i], expenses[i]));
        }

        return new YearlySummaryResponse(year, months);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryBreakdownResponse categoryBreakdown(Long userId, int year, int month, CategoryType type) {
        YearMonth ym = YearMonth.of(year, month);
        List<Object[]> results = recordRepository.categoryBreakdown(
                userId, type, ym.atDay(1), ym.atEndOfMonth());

        BigDecimal totalAmount = results.stream()
                .map(r -> (BigDecimal) r[2])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CategoryBreakdownResponse.CategoryBreakdownItem> items = new ArrayList<>();
        for (Object[] row : results) {
            String categoryName = (String) row[0];
            Long categoryId = (Long) row[1];
            BigDecimal total = (BigDecimal) row[2];
            long count = (Long) row[3];

            BigDecimal percentage = totalAmount.compareTo(BigDecimal.ZERO) > 0
                    ? total.multiply(BigDecimal.valueOf(100))
                            .divide(totalAmount, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            items.add(new CategoryBreakdownResponse.CategoryBreakdownItem(
                    categoryId, categoryName, total, percentage, count));
        }

        return new CategoryBreakdownResponse(year, month, type, totalAmount, items);
    }

    private RecordResponse toResponse(Record record) {
        RecordResponse resp = new RecordResponse();
        resp.setId(record.getId());
        resp.setCategoryId(record.getCategory().getId());
        resp.setCategoryName(record.getCategory().getName());
        resp.setCategoryIcon(record.getCategory().getIcon());
        resp.setType(record.getType());
        resp.setAmount(record.getAmount());
        resp.setDescription(record.getDescription());
        resp.setRecordDate(record.getRecordDate());
        resp.setCreatedAt(record.getCreatedAt());
        return resp;
    }

    @SuppressWarnings("unchecked")
    private <T> T ref(Class<T> clazz, Long id) {
        try {
            T entity = (T) clazz.getDeclaredConstructor().newInstance();
            clazz.getMethod("setId", Long.class).invoke(entity, id);
            return entity;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create reference", e);
        }
    }
}
