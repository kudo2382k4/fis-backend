package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class SalesOrderResponse {
    private UUID id;
    private UUID customerId;
    private String customerName;
    private String customerPhone;
    private String status;
    private BigDecimal totalAmount;
    private String notes;
    private String createdByEmail;
    private LocalDateTime createdAt;
    private List<SalesOrderItemResponse> items;
}
