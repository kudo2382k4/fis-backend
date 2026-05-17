package com.fis.fis_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class LowStockAlertDto {
    private UUID variantId;
    private String sku;
    private String productName;
    private String color;
    private String size;
    private Integer availableStock;
    private Integer lowStockThreshold;
}
