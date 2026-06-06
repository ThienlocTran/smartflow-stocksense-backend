package com.stocksense.backend.controller;

import com.stocksense.backend.dto.request.InventoryTransactionRequest;
import com.stocksense.backend.dto.response.InventoryTransactionResponse;
import com.stocksense.backend.service.InventoryTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class InventoryTransactionController {

    private final InventoryTransactionService inventoryTransactionService;

    @PostMapping
    public ResponseEntity<InventoryTransactionResponse> record(@Valid @RequestBody InventoryTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryTransactionService.record(request));
    }

    @GetMapping
    public ResponseEntity<List<InventoryTransactionResponse>> getAll() {
        return ResponseEntity.ok(inventoryTransactionService.getAll());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<InventoryTransactionResponse>> getByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryTransactionService.getByProduct(productId));
    }
}
