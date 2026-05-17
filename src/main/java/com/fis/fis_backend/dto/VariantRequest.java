package com.fis.fis_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class VariantRequest {
    private UUID id; // For update

    @NotBlank
    private String sku;

    private String color;

    private String size;

    private BigDecimal price;

    private BigDecimal cost;

    private Integer lowStockThreshold = 5;

    private String imageUrl;
}
