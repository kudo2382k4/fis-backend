package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.InventoryTransactionDto;
import com.fis.fis_backend.dto.StockAdjustmentRequest;
import com.fis.fis_backend.dto.StockLevelDto;
import com.fis.fis_backend.entity.*;
import com.fis.fis_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final StockLevelRepository stockLevelRepository;
    private final ProductVariantRepository variantRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final InventoryAdjustmentRepository adjustmentRepository;
    private final UserRepository userRepository;

    public List<StockLevelDto> getStockByVariantId(UUID variantId) {
        return stockLevelRepository.findByVariantId(variantId).stream().map(sl -> {
            StockLevelDto dto = new StockLevelDto();
            dto.setVariantId(sl.getVariant().getId());
            dto.setStorageLocationId(sl.getStorageLocation().getId());
            dto.setStorageLocationName(sl.getStorageLocation().getName());
            dto.setQuantity(sl.getQuantity());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<InventoryTransactionDto> getTransactionsByVariantId(UUID variantId) {
        return transactionRepository.findByVariantId(variantId).stream().map(t -> {
            InventoryTransactionDto dto = new InventoryTransactionDto();
            dto.setId(t.getId());
            dto.setVariantId(t.getVariant().getId());
            dto.setStorageLocationId(t.getStorageLocation().getId());
            dto.setTransactionType(t.getTransactionType().name());
            dto.setQuantityChanged(t.getQuantityChanged());
            dto.setReferenceId(t.getReferenceId());
            dto.setPerformedBy(t.getPerformedBy().getEmail());
            dto.setCreatedAt(t.getCreatedAt());
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void adjustStock(StockAdjustmentRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProductVariant variant = variantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new RuntimeException("Variant not found"));

        StorageLocation location = storageLocationRepository.findById(request.getStorageLocationId())
                .orElseThrow(() -> new RuntimeException("Storage Location not found"));

        StockLevel stockLevel = stockLevelRepository.findByVariantIdAndStorageLocationId(variant.getId(), location.getId())
                .orElseGet(() -> {
                    StockLevel newSl = new StockLevel();
                    newSl.setVariant(variant);
                    newSl.setStorageLocation(location);
                    newSl.setQuantity(0);
                    return newSl;
                });

        int oldQuantity = stockLevel.getQuantity();
        int newQuantity = request.getActualQuantity();
        int diff = newQuantity - oldQuantity;

        if (diff == 0) return; // Nothing to adjust

        // Update StockLevel
        stockLevel.setQuantity(newQuantity);
        stockLevelRepository.save(stockLevel);

        // Update Variant global stock
        variant.setTotalStock(variant.getTotalStock() + diff);
        variant.setAvailableStock(variant.getAvailableStock() + diff);
        variantRepository.save(variant);

        // Record Adjustment
        InventoryAdjustment adjustment = new InventoryAdjustment();
        adjustment.setVariant(variant);
        adjustment.setStorageLocation(location);
        adjustment.setQuantityChanged(diff);
        adjustment.setReason(request.getReason());
        adjustment.setAdjustedBy(user);
        InventoryAdjustment savedAdjustment = adjustmentRepository.save(adjustment);

        // Record Transaction
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setVariant(variant);
        transaction.setStorageLocation(location);
        transaction.setTransactionType(TransactionType.ADJUSTMENT);
        transaction.setQuantityChanged(diff);
        transaction.setReferenceId("ADJ-" + savedAdjustment.getId());
        transaction.setPerformedBy(user);
        transactionRepository.save(transaction);
    }
}
