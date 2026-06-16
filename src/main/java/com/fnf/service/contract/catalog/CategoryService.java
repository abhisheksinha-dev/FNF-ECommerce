package com.fnf.service.contract.catalog;

import com.fnf.dto.request.catalog.CategoryRequestDto;
import com.fnf.dto.response.catalog.CategoryResponseDto;
import com.fnf.dto.response.common.ApiResponse;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    ApiResponse<CategoryResponseDto> createCategory(CategoryRequestDto request);

    ApiResponse<List<CategoryResponseDto>> getAllCategories(boolean showAll);

    ApiResponse<CategoryResponseDto> getCategoryById(UUID id);

    ApiResponse<CategoryResponseDto> updateCategory(UUID id, CategoryRequestDto request);

    ApiResponse<Void> deleteCategory(UUID id);
}
