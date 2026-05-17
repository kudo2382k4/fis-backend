package com.fis.fis_backend.controller;

import com.fis.fis_backend.dto.StockAdjustmentRequest;
import com.fis.fis_backend.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    @GetMapping("/stock/{variantId}")
    public ResponseEntity<?> getStockByVariantId(@PathVariable UUID variantId) {
        return ResponseEntity.ok(service.getStockByVariantId(variantId));
    }

    @GetMapping("/transactions/{variantId}")
    public ResponseEntity<?> getTransactionsByVariantId(@PathVariable UUID variantId) {
        return ResponseEntity.ok(service.getTransactionsByVariantId(variantId));
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_STAFF')")
    public ResponseEntity<?> adjustStock(@Valid @RequestBody StockAdjustmentRequest request, Authentication authentication) {
        String userEmail = authentication.getName();
        service.adjustStock(request, userEmail);
        return ResponseEntity.ok("Stock adjusted successfully");
    }
}
