package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class PurchaseOrderResponse {
    private UUID id;
    private UUID supplierId;
    private String supplierName;
    private String status;
    private BigDecimal totalAmount;
    private String notes;
    private LocalDate expectedDate;
    private String createdByEmail;
    private LocalDateTime createdAt;
    private List<PurchaseOrderItemResponse> items;
}
