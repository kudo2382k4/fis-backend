package com.fis.fis_backend.controller;

import com.fis.fis_backend.service.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_OWNER')")
public class ReportController {

    private final ReportingService service;

    @GetMapping("/revenue/daily")
    public ResponseEntity<?> getDailyRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.getDailyRevenue(from, to));
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<?> getLowStockAlerts() {
        return ResponseEntity.ok(service.getLowStockAlerts());
    }

    @GetMapping("/inventory/movements")
    public ResponseEntity<?> getStockMovements(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.getStockMovementSummary(from, to));
    }

    @GetMapping("/top-selling-products")
    public ResponseEntity<?> getTopSellingProducts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(service.getTopSellingProducts(from, to, limit));
    }

    @GetMapping("/recent-orders")
    public ResponseEntity<?> getRecentOrders(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getRecentOrders(limit));
    }

    @GetMapping("/top-customers")
    public ResponseEntity<?> getTopCustomers(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(service.getTopCustomers(limit));
    }
}
