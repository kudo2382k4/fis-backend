package com.fis.fis_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecentOrderDto {
    private UUID orderId;
    private String customerName;
    private String customerPhone;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}
