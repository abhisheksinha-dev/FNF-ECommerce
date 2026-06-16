package com.fnf.controller.catalog;

import com.fnf.dto.request.catalog.BrandRequestDto;
import com.fnf.dto.response.catalog.BrandResponseDto;
import com.fnf.dto.response.common.ApiResponse;
import com.fnf.service.contract.catalog.BrandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BrandResponseDto> createBrand(@Valid @RequestBody BrandRequestDto requestDto) {
        return brandService.createBrand(requestDto);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<BrandResponseDto>> getAllBrands(
            @RequestParam(required = false, defaultValue = "false") boolean showAll
    ) {
        return brandService.getAllBrands(showAll);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<BrandResponseDto> getBrandById(@PathVariable UUID id) {
        return brandService.getBrandById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<BrandResponseDto> updateBrand(
            @PathVariable UUID id, @RequestBody @Valid BrandRequestDto request
    ) {
        return brandService.updateBrand(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> deleteBrand(@PathVariable UUID id) {
        return brandService.deleteBrand(id);
    }
}
