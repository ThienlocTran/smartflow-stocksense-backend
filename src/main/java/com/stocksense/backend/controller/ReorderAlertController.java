package com.stocksense.backend.controller;

import com.stocksense.backend.dto.response.ReorderAlertResponse;
import com.stocksense.backend.service.ReorderAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class ReorderAlertController {

    private final ReorderAlertService reorderAlertService;

    @GetMapping
    public ResponseEntity<List<ReorderAlertResponse>> getAllAlerts() {
        return ResponseEntity.ok(reorderAlertService.getAllAlerts());
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<ReorderAlertResponse> resolve(@PathVariable Long id) {
        return ResponseEntity.ok(reorderAlertService.resolve(id));
    }
}
