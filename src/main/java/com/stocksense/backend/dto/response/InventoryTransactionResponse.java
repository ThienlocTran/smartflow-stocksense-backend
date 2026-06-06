package com.stocksense.backend.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InventoryTransactionResponse {

    private Long id;
    private Long productId;
    private String productName;
    private Long warehouseId;
    private String warehouseName;
    private String transactionType;
    private Long quantity;
    private String note;
    private LocalDateTime createdAt;
}
