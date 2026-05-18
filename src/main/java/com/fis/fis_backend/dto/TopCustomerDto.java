package com.fis.fis_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopCustomerDto {
    private UUID customerId;
    private String customerName;
    private String customerPhone;
    private Long totalOrders;
    private BigDecimal totalSpent;
}
