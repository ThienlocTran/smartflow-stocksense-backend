package com.stocksense.backend.service;

import com.stocksense.backend.dto.response.ReorderAlertResponse;

import java.util.List;

public interface ReorderAlertService {

    List<ReorderAlertResponse> getAllAlerts();

    ReorderAlertResponse resolve(Long id);
}
