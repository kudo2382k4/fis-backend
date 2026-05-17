package com.fis.fis_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class DailyRevenueDto {
    private LocalDate date;
    private Long totalOrders;
    private BigDecimal totalRevenue;
}
