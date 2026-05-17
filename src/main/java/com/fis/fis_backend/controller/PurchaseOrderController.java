package com.fis.fis_backend.controller;

import com.fis.fis_backend.dto.PurchaseOrderRequest;
import com.fis.fis_backend.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService service;

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllPOs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getPOById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    public ResponseEntity<?> create(@Valid @RequestBody PurchaseOrderRequest request, Authentication auth) {
        return ResponseEntity.ok(service.createPO(request, auth.getName()));
    }

    @PatchMapping("/{id}/receive")
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    public ResponseEntity<?> receiveGoods(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.ok(service.receiveGoods(id, auth.getName()));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('ROLE_OWNER')")
    public ResponseEntity<?> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(service.cancelPO(id));
    }
}
