package com.stocksense.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductRequest {

    @NotBlank
    private String sku;

    @NotBlank
    private String name;

    private String unit;

    private String category;

    @Min(0)
    private Long minStockThreshold;
}
