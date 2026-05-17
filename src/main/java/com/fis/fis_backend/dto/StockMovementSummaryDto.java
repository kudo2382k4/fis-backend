package com.fis.fis_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class StockMovementSummaryDto {
    private String variantSku;
    private String productName;
    private Integer totalIn;
    private Integer totalOut;
    private Integer netChange;
    private BigDecimal estimatedRevenue;
}
