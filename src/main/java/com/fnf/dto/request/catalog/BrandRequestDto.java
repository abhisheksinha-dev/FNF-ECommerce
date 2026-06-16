package com.fnf.dto.request.catalog;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BrandRequestDto {

    private String name;
    private String slug;
    private String description;
    private String logoUrl;
}
