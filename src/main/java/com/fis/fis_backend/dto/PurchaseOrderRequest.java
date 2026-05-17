package com.fis.fis_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class PurchaseOrderRequest {

    @NotNull
    private UUID supplierId;

    private String notes;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedDate;

    @Valid
    @NotEmpty
    private List<PurchaseOrderItemRequest> items;
}
