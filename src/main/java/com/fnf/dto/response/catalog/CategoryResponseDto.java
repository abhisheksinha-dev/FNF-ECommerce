package com.fnf.dto.response.catalog;

import com.fnf.entity.catalog.Category;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryResponseDto {

    private UUID id;
    private String name;
    private String slug;
    private String description;
    private String imageUrl;
    private Integer displayOrder;
    private UUID parentCategoryId;
    private boolean isActive;
    private Instant createdAt;
}
