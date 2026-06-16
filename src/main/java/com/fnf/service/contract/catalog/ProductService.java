package com.fnf.service.contract.catalog;

import com.fnf.dto.request.catalog.ProductRequestDto;
import com.fnf.dto.response.catalog.ProductResponseDto;
import com.fnf.dto.response.common.ApiResponse;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    ApiResponse<ProductResponseDto> createProduct(ProductRequestDto request);

    ApiResponse<List<ProductResponseDto>> getAllProducts(boolean showAll);

    ApiResponse<ProductResponseDto> getProductById(UUID id);

    ApiResponse<ProductResponseDto> updateProduct(UUID id, ProductRequestDto request);

    ApiResponse<Void> deleteProduct(UUID id);
}
