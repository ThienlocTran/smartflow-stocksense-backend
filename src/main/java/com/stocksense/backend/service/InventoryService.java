package com.stocksense.backend.service;

import com.stocksense.backend.dto.request.InventoryRequest;
import com.stocksense.backend.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryService {

    List<InventoryResponse> getAll();

    InventoryResponse upsert(InventoryRequest request);

    List<InventoryResponse> getByWarehouse(Long warehouseId);

    InventoryResponse getByProductAndWarehouse(Long productId, Long warehouseId);
}
