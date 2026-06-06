package com.stocksense.backend.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ProductResponse {

    private Long id;
    private String sku;
    private String name;
    private String unit;
    private String category;
    private Long minStockThreshold;
    private LocalDateTime createdAt;
}
