package com.stocksense.backend.controller;

import com.stocksense.backend.dto.request.InventoryRequest;
import com.stocksense.backend.dto.response.InventoryResponse;
import com.stocksense.backend.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAll() {
        return ResponseEntity.ok(inventoryService.getAll());
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> upsert(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.ok(inventoryService.upsert(request));
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<List<InventoryResponse>> getByWarehouse(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(inventoryService.getByWarehouse(warehouseId));
    }

    @GetMapping("/product/{productId}/warehouse/{warehouseId}")
    public ResponseEntity<InventoryResponse> getByProductAndWarehouse(@PathVariable Long productId,
                                                                       @PathVariable Long warehouseId) {
        return ResponseEntity.ok(inventoryService.getByProductAndWarehouse(productId, warehouseId));
    }
}
