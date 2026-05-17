package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class VariantResponse {
    private UUID id;
    private String sku;
    private String color;
    private String size;
    private BigDecimal price;
    private BigDecimal cost;
    private Integer totalStock;
    private Integer availableStock;
    private Integer lowStockThreshold;
    private String imageUrl;
}
