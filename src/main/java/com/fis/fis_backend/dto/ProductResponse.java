package com.fis.fis_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class ProductResponse {
    private UUID id;
    private String name;
    private String description;
    private UUID categoryId;
    private List<VariantResponse> variants;
}
