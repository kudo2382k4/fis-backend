package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class InventoryTransactionDto {
    private UUID id;
    private UUID variantId;
    private UUID storageLocationId;
    private String transactionType;
    private Integer quantityChanged;
    private String referenceId;
    private String performedBy;
    private LocalDateTime createdAt;
}
