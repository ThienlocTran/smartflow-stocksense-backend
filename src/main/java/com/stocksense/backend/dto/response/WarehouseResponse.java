package com.stocksense.backend.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WarehouseResponse {

    private Long id;
    private String name;
    private String location;
    private Long capacity;
    private String description;
    private LocalDateTime createdAt;
}
