package com.fis.fis_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CustomerDto {
    private UUID id;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String fullName;

    private String address;
}
