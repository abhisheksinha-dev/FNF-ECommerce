package com.fnf.service.impl.catalog;

import com.fnf.dto.request.catalog.ProductRequestDto;
import com.fnf.dto.response.catalog.ProductResponseDto;
import com.fnf.dto.response.common.ApiResponse;
import com.fnf.entity.catalog.Brand;
import com.fnf.entity.catalog.Category;
import com.fnf.entity.catalog.Product;
import com.fnf.enums.ErrorCode;
import com.fnf.exception.ApplicationException;
import com.fnf.repository.catalog.BrandRepository;
import com.fnf.repository.catalog.CategoryRepository;
import com.fnf.repository.catalog.ProductRepository;
import com.fnf.service.contract.catalog.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    @Override
    public ApiResponse<ProductResponseDto> createProduct(ProductRequestDto request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Product SKU already exists"
            );
        }
        if (productRepository.existsBySlug(request.getSlug())) {
            throw new ApplicationException(
                    ErrorCode.DUPLICATE_RESOURCE,
                    HttpStatus.CONFLICT,
                    "Product slug already exists"
            );
        }
        Category category = categoryRepository
                .findByIdAndIsDeletedFalse(request.getCategoryId())
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository
                    .findByIdAndIsDeletedFalse(request.getBrandId())
                    .orElseThrow(() -> new ApplicationException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            HttpStatus.NOT_FOUND,
                            "Brand not found"
                    ));
        }
        if (request.getSellingPrice()
                .compareTo(request.getMrp()) > 0) {

            throw new ApplicationException(
                    ErrorCode.INVALID_REQUEST,
                    HttpStatus.BAD_REQUEST,
                    "Selling price cannot be greater than MRP"
            );
        }
        if (request.getStockQuantity() < 0) {

            throw new ApplicationException(
                    ErrorCode.INVALID_REQUEST,
                    HttpStatus.BAD_REQUEST,
                    "Stock quantity cannot be negative"
            );
        }
        if (request.getUnitValue().compareTo(BigDecimal.ZERO) <= 0) {

            throw new ApplicationException(
                    ErrorCode.INVALID_REQUEST,
                    HttpStatus.BAD_REQUEST,
                    "Unit value must be greater than zero"
            );
        }

        Product product = Product.builder()
                .name(request.getName().trim())
                .slug(request.getSlug().trim())
                .sku(request.getSku().trim())
                .shortDescription(request.getShortDescription())
                .longDescription(request.getLongDescription())
                .mrp(request.getMrp())
                .sellingPrice(request.getSellingPrice())
                .stockQuantity(request.getStockQuantity())
                .unitValue(request.getUnitValue())
                .unitType(request.getUnitType())
                .category(category)
                .brand(brand)
                .build();

        Product savedProduct = productRepository.save(product);
        ProductResponseDto response = entityToResponse(savedProduct);

        return new ApiResponse<>(HttpStatus.CREATED, "Product created successfully", response);
    }

    @Override
    public ApiResponse<List<ProductResponseDto>> getAllProducts(boolean showAll) {

        List<Product> products;

        if (showAll) {
            products = productRepository.findAll();
        } else {
            products = productRepository
                    .findAllByIsActiveTrueAndIsDeletedFalse();
        }

        List<ProductResponseDto> response = products
                .stream()
                .map(this::entityToResponse)
                .toList();

        return new ApiResponse<>(HttpStatus.OK, "Products retrieved successfully", response);
    }

    @Override
    public ApiResponse<ProductResponseDto> getProductById(UUID id) {

        Product product = productRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        ProductResponseDto response = entityToResponse(product);
        return new ApiResponse<>(HttpStatus.OK, "Product found successfully", response);
    }

    @Override
    public ApiResponse<ProductResponseDto> updateProduct(UUID id, ProductRequestDto request) {
        Product product = productRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        if (StringUtils.hasText(request.getName())) {
            product.setName(request.getName().trim());
        }
        if (StringUtils.hasText(request.getSlug()) && !product.getSlug().equalsIgnoreCase(request.getSlug())) {
            if (productRepository.existsBySlug(request.getSlug())) {
                throw new ApplicationException(
                        ErrorCode.DUPLICATE_RESOURCE,
                        HttpStatus.CONFLICT,
                        "Product slug already exists"
                );
            }

            product.setSlug(request.getSlug().trim());
        }
        if (StringUtils.hasText(request.getSku()) && !product.getSku().equalsIgnoreCase(request.getSku())) {
            if (productRepository.existsBySku(request.getSku())) {
                throw new ApplicationException(
                        ErrorCode.DUPLICATE_RESOURCE,
                        HttpStatus.CONFLICT,
                        "Product SKU already exists"
                );
            }

            product.setSku(request.getSku().trim());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndIsDeletedFalse(request.getCategoryId())
                    .orElseThrow(() -> new ApplicationException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            HttpStatus.NOT_FOUND,
                            "Category not found"
                    ));

            product.setCategory(category);
        }
        if (request.getBrandId() != null) {

            Brand brand = brandRepository.findByIdAndIsDeletedFalse(request.getBrandId())
                    .orElseThrow(() -> new ApplicationException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            HttpStatus.NOT_FOUND,
                            "Brand not found"
                    ));

            product.setBrand(brand);
        }
        BigDecimal mrp = request.getMrp() != null
                        ? request.getMrp()
                        : product.getMrp();

        BigDecimal sellingPrice = request.getSellingPrice() != null
                        ? request.getSellingPrice()
                        : product.getSellingPrice();

        if (sellingPrice.compareTo(mrp) > 0) {
            throw new ApplicationException(
                    ErrorCode.INVALID_REQUEST,
                    HttpStatus.BAD_REQUEST,
                    "Selling price cannot be greater than MRP"
            );
        }
        if (request.getMrp() != null) {
            product.setMrp(request.getMrp());
        }

        if (request.getSellingPrice() != null) {
            product.setSellingPrice(request.getSellingPrice());
        }

        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }

        if (request.getUnitValue() != null) {
            product.setUnitValue(request.getUnitValue());
        }

        if (request.getUnitType() != null) {
            product.setUnitType(request.getUnitType());
        }

        if (StringUtils.hasText(request.getShortDescription())) {
            product.setShortDescription(request.getShortDescription());
        }

        if (StringUtils.hasText(request.getLongDescription())) {
            product.setLongDescription(request.getLongDescription());
        }

        Product updatedProduct = productRepository.save(product);
        ProductResponseDto response = entityToResponse(updatedProduct);

        return new ApiResponse<>(HttpStatus.OK, "Product updated successfully", response);
    }

    @Override
    public ApiResponse<Void> deleteProduct(UUID id) {

        Product product = productRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        product.setIsActive(false);
        product.setIsDeleted(true);

        productRepository.save(product);

        return new ApiResponse<>(HttpStatus.OK, "Product deleted successfully", null);
    }

    private ProductResponseDto entityToResponse(Product product) {

        return ProductResponseDto.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .sku(product.getSku())
                .shortDescription(product.getShortDescription())
                .longDescription(product.getLongDescription())
                .mrp(product.getMrp())
                .sellingPrice(product.getSellingPrice())
                .stockQuantity(product.getStockQuantity())
                .unitValue(product.getUnitValue())
                .unitType(product.getUnitType())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .brandId(
                        product.getBrand() != null
                                ? product.getBrand().getId()
                                : null
                )
                .brandName(
                        product.getBrand() != null
                                ? product.getBrand().getName()
                                : null
                )
                .isActive(product.getIsActive())
                .createdAt(product.getCreatedAt())
                .build();
    }
}
