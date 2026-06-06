package com.stocksense.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryRequest {

    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;

    @Min(0)
    private Long quantity;
}
