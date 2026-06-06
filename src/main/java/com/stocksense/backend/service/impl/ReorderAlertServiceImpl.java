package com.stocksense.backend.service.impl;

import com.stocksense.backend.dto.response.ReorderAlertResponse;
import com.stocksense.backend.entity.ReorderAlert;
import com.stocksense.backend.exception.ResourceNotFoundException;
import com.stocksense.backend.repository.ReorderAlertRepository;
import com.stocksense.backend.service.ReorderAlertService;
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
public class ReorderAlertServiceImpl implements ReorderAlertService {

    private final ReorderAlertRepository reorderAlertRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReorderAlertResponse> getAllAlerts() {
        return reorderAlertRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ReorderAlertResponse resolve(Long id) {
        ReorderAlert alert = reorderAlertRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("ReorderAlert not found, id: {}", id);
                    return new ResourceNotFoundException("ReorderAlert not found with id: " + id);
                });

        if (!"OPEN".equals(alert.getStatus())) {
            throw new IllegalStateException("Alert is not in OPEN status, current status: " + alert.getStatus());
        }

        log.info("Resolving reorder alert id: {}", id);
        alert.setStatus("RESOLVED");
        return toResponse(reorderAlertRepository.save(alert));
    }

    private ReorderAlertResponse toResponse(ReorderAlert alert) {
        ReorderAlertResponse response = new ReorderAlertResponse();
        response.setId(alert.getId());
        response.setProductId(alert.getProduct().getId());
        response.setProductName(alert.getProduct().getName());
        response.setWarehouseId(alert.getWarehouse().getId());
        response.setWarehouseName(alert.getWarehouse().getName());
        response.setAlertDate(alert.getAlertDate());
        response.setForecastedStock(alert.getForecastedStock());
        response.setThreshold(alert.getThreshold());
        response.setStatus(alert.getStatus());
        response.setRecommendedOrderQty(alert.getRecommendedOrderQty());
        response.setCreatedAt(alert.getCreatedAt());
        return response;
    }
}
