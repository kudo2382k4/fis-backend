package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class PurchaseOrderItemResponse {
    private UUID id;
    private UUID variantId;
    private String variantSku;
    private String variantColor;
    private String variantSize;
    private UUID storageLocationId;
    private String storageLocationName;
    private Integer quantity;
    private BigDecimal unitCost;
    private BigDecimal subtotal;
}
