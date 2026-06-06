package com.stocksense.backend.service.impl;

import com.stocksense.backend.dto.request.InventoryTransactionRequest;
import com.stocksense.backend.dto.response.InventoryTransactionResponse;
import com.stocksense.backend.entity.Inventory;
import com.stocksense.backend.entity.InventoryTransaction;
import com.stocksense.backend.entity.Product;
import com.stocksense.backend.entity.Warehouse;
import com.stocksense.backend.exception.ResourceNotFoundException;
import com.stocksense.backend.repository.InventoryRepository;
import com.stocksense.backend.repository.InventoryTransactionRepository;
import com.stocksense.backend.repository.ProductRepository;
import com.stocksense.backend.repository.WarehouseRepository;
import com.stocksense.backend.service.InventoryTransactionService;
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
public class InventoryTransactionServiceImpl implements InventoryTransactionService {

    private final InventoryTransactionRepository transactionRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    public InventoryTransactionResponse record(InventoryTransactionRequest request) {
        log.info("Recording transaction, type: {}, productId: {}, warehouseId: {}, quantity: {}",
                request.getTransactionType(), request.getProductId(), request.getWarehouseId(), request.getQuantity());

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with id: " + request.getWarehouseId()));

        // Update inventory atomically with the transaction record
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())
                .orElseGet(() -> {
                    Inventory newInventory = new Inventory();
                    newInventory.setProduct(product);
                    newInventory.setWarehouse(warehouse);
                    newInventory.setQuantity(0L);
                    return newInventory;
                });

        if ("IN".equalsIgnoreCase(request.getTransactionType())) {
            inventory.setQuantity(inventory.getQuantity() + request.getQuantity());
        } else if ("OUT".equalsIgnoreCase(request.getTransactionType())) {
            long newQuantity = inventory.getQuantity() - request.getQuantity();
            if (newQuantity < 0) {
                throw new IllegalStateException("Insufficient stock");
            }
            inventory.setQuantity(newQuantity);
        }
        inventoryRepository.save(inventory);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setWarehouse(warehouse);
        transaction.setTransactionType(request.getTransactionType().toUpperCase());
        transaction.setQuantity(request.getQuantity());
        transaction.setNote(request.getNote());

        return toResponse(transactionRepository.save(transaction));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryTransactionResponse> getByProduct(Long productId) {
        return transactionRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryTransactionResponse> getAll() {
        return transactionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private InventoryTransactionResponse toResponse(InventoryTransaction transaction) {
        InventoryTransactionResponse response = new InventoryTransactionResponse();
        response.setId(transaction.getId());
        response.setProductId(transaction.getProduct().getId());
        response.setProductName(transaction.getProduct().getName());
        response.setWarehouseId(transaction.getWarehouse().getId());
        response.setWarehouseName(transaction.getWarehouse().getName());
        response.setTransactionType(transaction.getTransactionType());
        response.setQuantity(transaction.getQuantity());
        response.setNote(transaction.getNote());
        response.setCreatedAt(transaction.getCreatedAt());
        return response;
    }
}
