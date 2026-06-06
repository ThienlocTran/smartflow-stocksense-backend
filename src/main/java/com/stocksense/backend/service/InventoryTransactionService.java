package com.stocksense.backend.service;

import com.stocksense.backend.dto.request.InventoryTransactionRequest;
import com.stocksense.backend.dto.response.InventoryTransactionResponse;

import java.util.List;

public interface InventoryTransactionService {

    InventoryTransactionResponse record(InventoryTransactionRequest request);

    List<InventoryTransactionResponse> getByProduct(Long productId);

    List<InventoryTransactionResponse> getAll();
}
