package com.fnf.dto.request.catalog;

import com.fnf.enums.UnitType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class ProductRequestDto {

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
    private UUID brandId;
    private List<String> imageUrls;
}
