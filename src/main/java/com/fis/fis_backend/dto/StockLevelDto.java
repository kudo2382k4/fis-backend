package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class StockLevelDto {
    private UUID variantId;
    private UUID storageLocationId;
    private String storageLocationName;
    private Integer quantity;
}
