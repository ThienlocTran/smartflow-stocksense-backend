package com.stocksense.backend.service.impl;

import com.stocksense.backend.dto.request.WarehouseRequest;
import com.stocksense.backend.dto.response.WarehouseResponse;
import com.stocksense.backend.entity.Warehouse;
import com.stocksense.backend.exception.ResourceNotFoundException;
import com.stocksense.backend.repository.WarehouseRepository;
import com.stocksense.backend.service.WarehouseService;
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
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;

    @Override
    public WarehouseResponse create(WarehouseRequest request) {
        log.info("Creating warehouse, name: {}", request.getName());
        Warehouse warehouse = new Warehouse();
        warehouse.setName(request.getName());
        warehouse.setLocation(request.getLocation());
        warehouse.setCapacity(request.getCapacity());
        warehouse.setDescription(request.getDescription());
        return toResponse(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseResponse getById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Warehouse not found, id: {}", id);
                    return new ResourceNotFoundException("Warehouse not found with id: " + id);
                });
        return toResponse(warehouse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseResponse> getAll() {
        return warehouseRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public WarehouseResponse update(Long id, WarehouseRequest request) {
        log.info("Updating warehouse id: {}", id);
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Warehouse not found, id: {}", id);
                    return new ResourceNotFoundException("Warehouse not found with id: " + id);
                });
        warehouse.setName(request.getName());
        warehouse.setLocation(request.getLocation());
        warehouse.setCapacity(request.getCapacity());
        warehouse.setDescription(request.getDescription());
        return toResponse(warehouseRepository.save(warehouse));
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting warehouse id: {}", id);
        if (!warehouseRepository.existsById(id)) {
            log.warn("Warehouse not found, id: {}", id);
            throw new ResourceNotFoundException("Warehouse not found with id: " + id);
        }
        warehouseRepository.deleteById(id);
    }

    private WarehouseResponse toResponse(Warehouse warehouse) {
        WarehouseResponse response = new WarehouseResponse();
        response.setId(warehouse.getId());
        response.setName(warehouse.getName());
        response.setLocation(warehouse.getLocation());
        response.setCapacity(warehouse.getCapacity());
        response.setDescription(warehouse.getDescription());
        response.setCreatedAt(warehouse.getCreatedAt());
        return response;
    }
}
