package com.fis.fis_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopSellingProductDto {
    private String productName;
    private String sku;
    private String color;
    private String size;
    private Long totalQuantitySold;
    private BigDecimal totalRevenue;
}
