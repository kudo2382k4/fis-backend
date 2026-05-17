package com.fis.fis_backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class StockAdjustmentRequest {

    @NotNull
    private UUID variantId;

    @NotNull
    private UUID storageLocationId;

    @NotNull
    private Integer actualQuantity;

    private String reason;
}
