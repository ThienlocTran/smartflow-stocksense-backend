package com.stocksense.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryTransactionRequest {

    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;

    @NotBlank
    private String transactionType; // IN / OUT

    @Min(1)
    private Long quantity;

    private String note;
}
