package com.fis.fis_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class ProductRequest {

    @NotBlank
    private String name;

    private String description;

    private UUID categoryId;

    @Valid
    @NotEmpty
    private List<VariantRequest> variants;
}
