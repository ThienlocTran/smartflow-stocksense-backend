package com.stocksense.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WarehouseRequest {

    @NotBlank
    private String name;

    private String location;

    private Long capacity;

    private String description;
}
