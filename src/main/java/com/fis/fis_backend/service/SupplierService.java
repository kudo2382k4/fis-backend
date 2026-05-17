package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.SupplierDto;
import com.fis.fis_backend.entity.Supplier;
import com.fis.fis_backend.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository repository;

    public List<SupplierDto> getAll() {
        return repository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public SupplierDto getById(UUID id) {
        Supplier entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        return mapToDto(entity);
    }

    public SupplierDto create(SupplierDto dto) {
        Supplier entity = new Supplier();
        entity.setName(dto.getName());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setAddress(dto.getAddress());
        return mapToDto(repository.save(entity));
    }

    public SupplierDto update(UUID id, SupplierDto dto) {
        Supplier entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        entity.setName(dto.getName());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setAddress(dto.getAddress());
        return mapToDto(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }

    private SupplierDto mapToDto(Supplier entity) {
        SupplierDto dto = new SupplierDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setAddress(entity.getAddress());
        return dto;
    }
}
