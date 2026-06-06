package com.stocksense.backend.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ReorderAlertResponse {

    private Long id;
    private Long productId;
    private String productName;
    private Long warehouseId;
    private String warehouseName;
    private LocalDate alertDate;
    private BigDecimal forecastedStock;
    private Long threshold;
    private String status;
    private Long recommendedOrderQty;
    private LocalDateTime createdAt;
}
