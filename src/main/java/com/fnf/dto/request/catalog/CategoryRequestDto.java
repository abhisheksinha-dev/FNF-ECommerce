package com.fnf.dto.request.catalog;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
public class CategoryRequestDto {

    private String name;
    private String slug;
    private String description;
    private String imageUrl;
    private Integer displayOrder;
    private UUID parentCategoryId;
}
