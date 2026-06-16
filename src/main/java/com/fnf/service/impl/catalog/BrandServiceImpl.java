package com.fnf.service.impl.catalog;

import com.fnf.dto.request.catalog.BrandRequestDto;
import com.fnf.dto.response.catalog.BrandResponseDto;
import com.fnf.dto.response.common.ApiResponse;
import com.fnf.entity.catalog.Brand;
import com.fnf.enums.ErrorCode;
import com.fnf.exception.ApplicationException;
import com.fnf.repository.catalog.BrandRepository;
import com.fnf.service.contract.catalog.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    public ApiResponse<BrandResponseDto> createBrand(BrandRequestDto request) {
        if (brandRepository.existsByName(request.getName())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Brand name already exists"
            );
        }

        if (brandRepository.existsBySlug(request.getSlug())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Brand slug already exists"
            );
        }

        Brand brand = Brand.builder()
                .name(request.getName().trim())
                .slug(request.getSlug())
                .description(request.getDescription())
                .logoUrl(request.getLogoUrl())
                .build();

        Brand savedBrand = brandRepository.save(brand);
        BrandResponseDto response = entityToResponse(savedBrand);

        return new ApiResponse<>(HttpStatus.CREATED, "Brand created successfully", response);
    }

    @Override
    public ApiResponse<List<BrandResponseDto>> getAllBrands(boolean showAll) {
        List<Brand> brands;

        if (showAll) {
            brands = brandRepository.findAll();
        } else {
            brands = brandRepository.findAllByIsActiveTrueAndIsDeletedFalse();
        }

        List<BrandResponseDto> response = brands.stream()
                .map(this::entityToResponse)
                .toList();

        return new ApiResponse<>(HttpStatus.OK, "Brands retrieved successfully", response);
    }

    @Override
    public ApiResponse<BrandResponseDto> getBrandById(UUID id) {
        Brand brand = brandRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Brand not found"
                ));

        BrandResponseDto response = entityToResponse(brand);
        return new ApiResponse<>(HttpStatus.OK, "Brand found successfully", response);
    }

    @Override
    public ApiResponse<BrandResponseDto> updateBrand(UUID id, BrandRequestDto request) {
        Brand brand = brandRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Brand not found"
                ));

        if (StringUtils.hasText(request.getName()) && !brand.getName().equalsIgnoreCase(request.getName())) {
            if (brandRepository.existsByName(request.getName())) {
                throw new ApplicationException(
                        ErrorCode.DUPLICATE_RESOURCE,
                        HttpStatus.CONFLICT,
                        "Brand name already exists"
                );
            }
            brand.setName(request.getName());
        }
        if (StringUtils.hasText(request.getSlug())) {
            brand.setSlug(request.getSlug());
        }
        if (StringUtils.hasText(request.getDescription())) {
            brand.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getLogoUrl())) {
            brand.setLogoUrl(request.getLogoUrl());
        }

        Brand updatedBrand = brandRepository.save(brand);
        BrandResponseDto response = entityToResponse(updatedBrand);

        return new ApiResponse<>(HttpStatus.OK, "Brand updated successfully", response);
    }

    @Override
    public ApiResponse<Void> deleteBrand(UUID id) {
        Brand brand = brandRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Brand not found"
                ));

        brand.setIsActive(false);
        brand.setIsDeleted(true);

        brandRepository.save(brand);
        return new ApiResponse<>(HttpStatus.OK, "Brand deleted successfully", null);
    }

    private BrandResponseDto entityToResponse(Brand brand) {

        return BrandResponseDto.builder()
                .name(brand.getName())
                .id(brand.getId())
                .description(brand.getDescription())
                .logoUrl(brand.getLogoUrl())
                .slug(brand.getSlug())
                .createdAt(brand.getCreatedAt())
                .isActive(brand.getIsActive())
                .build();
    }
}
