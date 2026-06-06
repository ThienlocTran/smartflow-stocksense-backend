package com.stocksense.backend.service.impl;

import com.stocksense.backend.dto.request.InventoryRequest;
import com.stocksense.backend.dto.response.InventoryResponse;
import com.stocksense.backend.entity.Inventory;
import com.stocksense.backend.entity.Product;
import com.stocksense.backend.entity.Warehouse;
import com.stocksense.backend.exception.ResourceNotFoundException;
import com.stocksense.backend.repository.InventoryRepository;
import com.stocksense.backend.repository.ProductRepository;
import com.stocksense.backend.repository.WarehouseRepository;
import com.stocksense.backend.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAll() {
        return inventoryRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public InventoryResponse upsert(InventoryRequest request) {
        log.info("Upserting inventory, productId: {}, warehouseId: {}", request.getProductId(), request.getWarehouseId());

        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())
                .orElseGet(() -> {
                    Product product = productRepository.findById(request.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));
                    Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                            .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with id: " + request.getWarehouseId()));
                    Inventory newInventory = new Inventory();
                    newInventory.setProduct(product);
                    newInventory.setWarehouse(warehouse);
                    return newInventory;
                });

        inventory.setQuantity(request.getQuantity());
        return toResponse(inventoryRepository.save(inventory));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getByWarehouse(Long warehouseId) {
        return inventoryRepository.findByWarehouseId(warehouseId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getByProductAndWarehouse(Long productId, Long warehouseId) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> {
                    log.warn("Inventory not found, productId: {}, warehouseId: {}", productId, warehouseId);
                    return new ResourceNotFoundException(
                            "Inventory not found for productId: " + productId + ", warehouseId: " + warehouseId);
                });
        return toResponse(inventory);
    }

    private InventoryResponse toResponse(Inventory inventory) {
        InventoryResponse response = new InventoryResponse();
        response.setId(inventory.getId());
        response.setProductId(inventory.getProduct().getId());
        response.setProductName(inventory.getProduct().getName());
        response.setProductSku(inventory.getProduct().getSku());
        response.setWarehouseId(inventory.getWarehouse().getId());
        response.setWarehouseName(inventory.getWarehouse().getName());
        response.setQuantity(inventory.getQuantity());
        response.setUpdatedAt(inventory.getUpdatedAt());
        return response;
    }
}
