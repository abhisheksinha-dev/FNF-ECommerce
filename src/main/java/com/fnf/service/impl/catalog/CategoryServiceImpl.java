package com.fnf.service.impl.catalog;

import com.fnf.dto.request.catalog.CategoryRequestDto;
import com.fnf.dto.response.catalog.CategoryResponseDto;
import com.fnf.dto.response.common.ApiResponse;
import com.fnf.entity.catalog.Category;
import com.fnf.enums.ErrorCode;
import com.fnf.exception.ApplicationException;
import com.fnf.repository.catalog.CategoryRepository;
import com.fnf.service.contract.catalog.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public ApiResponse<CategoryResponseDto> createCategory(CategoryRequestDto request) {

        if (categoryRepository.existsByName(request.getName())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        if (categoryRepository.existsBySlug(request.getSlug())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Category slug already exists"
            );
        }

        Category parentCategory = null;
        if (request.getParentCategoryId() != null) {
            parentCategory = categoryRepository.findById(request.getParentCategoryId())
                    .orElseThrow(() -> new ApplicationException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            HttpStatus.NOT_FOUND,
                            "Parent category not found"
                    ));
        }

        Category category = Category.builder()
                .name(request.getName().trim())
                .slug(request.getSlug())
                .description(request.getDescription())
                .displayOrder(request.getDisplayOrder())
                .imageUrl(request.getImageUrl())
                .parentCategory(parentCategory)
                .build();

        Category savedCategory = categoryRepository.save(category);

        CategoryResponseDto response = entityToResponse(savedCategory);

        return new ApiResponse<>(HttpStatus.CREATED, "Category created successfully", response);
    }

    @Override
    public ApiResponse<List<CategoryResponseDto>> getAllCategories(boolean showAll) {
        List<Category> categories;

        if (showAll) {
            categories = categoryRepository.findAll();
        } else {
            categories = categoryRepository.findAllByIsActiveTrueAndIsDeletedFalse();
        }

        List<CategoryResponseDto> response = categories.stream()
                .map(this::entityToResponse)
                .toList();

        return new ApiResponse<>(HttpStatus.OK, "Categories retrieved successfully", response);
    }

    @Override
    public ApiResponse<CategoryResponseDto> getCategoryById(UUID id) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        CategoryResponseDto response = entityToResponse(category);
        return new ApiResponse<>(HttpStatus.OK, "Category found successfully", response);
    }

    @Override
    public ApiResponse<CategoryResponseDto> updateCategory(UUID id, CategoryRequestDto request) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        if (StringUtils.hasText(request.getName()) && !category.getName().equalsIgnoreCase(request.getName())) {
            if (categoryRepository.existsByName(request.getName())) {
                throw new ApplicationException(
                        ErrorCode.DUPLICATE_RESOURCE,
                        HttpStatus.CONFLICT,
                        "Category name already exists"
                );
            }
            category.setName(request.getName());
        }
        if (StringUtils.hasText(request.getSlug())) {
            category.setSlug(request.getSlug());
        }
        if (StringUtils.hasText(request.getDescription())) {
            category.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getImageUrl())) {
            category.setImageUrl(request.getImageUrl());
        }
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getParentCategoryId() != null) {
            category.setParentCategory(categoryRepository.findById(request.getParentCategoryId()).orElse(null));
        }

        Category updatedCategory = categoryRepository.save(category);
        CategoryResponseDto response = entityToResponse(updatedCategory);

        return new ApiResponse<>(HttpStatus.OK, "Category updated successfully", response);
    }

    @Override
    public ApiResponse<Void> deleteCategory(UUID id) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        category.setIsActive(false);
        category.setIsDeleted(true);

        categoryRepository.save(category);
        return new ApiResponse<>(HttpStatus.OK, "Category deleted successfully", null);
    }

    private CategoryResponseDto entityToResponse(Category category) {

        return CategoryResponseDto.builder()
                .name(category.getName())
                .id(category.getId())
                .description(category.getDescription())
                .parentCategoryId(category.getParentCategory() != null
                        ? category.getParentCategory().getId()
                        : null
                )
                .slug(category.getSlug())
                .displayOrder(category.getDisplayOrder())
                .createdAt(category.getCreatedAt())
                .isActive(category.getIsActive())
                .imageUrl(category.getImageUrl())
                .build();
    }
}
