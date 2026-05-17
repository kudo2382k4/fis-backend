package com.fis.fis_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SupplierDto {
    private UUID id;

    @NotBlank
    private String name;

    private String phoneNumber;

    private String address;
}
