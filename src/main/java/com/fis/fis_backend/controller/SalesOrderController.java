package com.fis.fis_backend.controller;

import com.fis.fis_backend.dto.SalesOrderRequest;
import com.fis.fis_backend.service.SalesOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sales-orders")
@RequiredArgsConstructor
public class SalesOrderController {

    private final SalesOrderService service;

    // Cả OWNER và STAFF đều xem được danh sách đơn hàng
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_STAFF')")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllOrders());
    }

    // Cả OWNER và STAFF đều xem được chi tiết đơn
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_STAFF')")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getOrderById(id));
    }

    // Cả OWNER và STAFF đều tạo được đơn hàng
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_STAFF')")
    public ResponseEntity<?> create(@Valid @RequestBody SalesOrderRequest request, Authentication auth) {
        return ResponseEntity.ok(service.createOrder(request, auth.getName()));
    }

    // Cả OWNER và STAFF đều xử lý (process) được đơn hàng
    @PatchMapping("/{id}/process")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_STAFF')")
    public ResponseEntity<?> process(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.ok(service.processOrder(id, auth.getName()));
    }

    // Chỉ OWNER được hủy đơn hàng (tránh STAFF tự ý hủy)
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    public ResponseEntity<?> cancel(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.ok(service.cancelOrder(id, auth.getName()));
    }
}
