package com.fis.fis_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class StorageLocationDto {
    private UUID id;

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    private String address;
}
