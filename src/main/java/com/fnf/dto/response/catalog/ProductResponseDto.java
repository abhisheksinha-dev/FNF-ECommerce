package com.fnf.dto.response.catalog;

import com.fnf.entity.catalog.Brand;
import com.fnf.entity.catalog.Category;
import com.fnf.enums.UnitType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductResponseDto {

    private UUID id;
    private String name;
    private String slug;
    private String sku;
    private String shortDescription;
    private String longDescription;
    private BigDecimal mrp;
    private BigDecimal sellingPrice;
    private Integer stockQuantity;
    private BigDecimal unitValue;
    private UnitType unitType;
    private UUID categoryId;
    private String categoryName;
    private UUID brandId;
    private String brandName;
    private Boolean isActive;
    private Instant createdAt;
}
