package com.fnf.service.contract.catalog;

import com.fnf.dto.request.catalog.BrandRequestDto;
import com.fnf.dto.response.catalog.BrandResponseDto;
import com.fnf.dto.response.common.ApiResponse;

import java.util.List;
import java.util.UUID;

public interface BrandService {

    ApiResponse<BrandResponseDto> createBrand(BrandRequestDto request);

    ApiResponse<List<BrandResponseDto>> getAllBrands(boolean showAll);

    ApiResponse<BrandResponseDto> getBrandById(UUID id);

    ApiResponse<BrandResponseDto> updateBrand(UUID id, BrandRequestDto request);

    ApiResponse<Void> deleteBrand(UUID id);
}