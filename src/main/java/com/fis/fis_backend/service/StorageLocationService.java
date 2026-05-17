package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.StorageLocationDto;
import com.fis.fis_backend.entity.StorageLocation;
import com.fis.fis_backend.repository.StorageLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StorageLocationService {

    private final StorageLocationRepository repository;

    public List<StorageLocationDto> getAll() {
        return repository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public StorageLocationDto getById(UUID id) {
        StorageLocation entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        return mapToDto(entity);
    }

    public StorageLocationDto create(StorageLocationDto dto) {
        if (repository.existsByCode(dto.getCode())) {
            throw new RuntimeException("Code already exists");
        }
        StorageLocation entity = new StorageLocation();
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setAddress(dto.getAddress());
        return mapToDto(repository.save(entity));
    }

    public StorageLocationDto update(UUID id, StorageLocationDto dto) {
        StorageLocation entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        entity.setName(dto.getName());
        entity.setAddress(dto.getAddress());
        // Do not update code usually, or check uniqueness if doing so
        return mapToDto(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }

    private StorageLocationDto mapToDto(StorageLocation entity) {
        StorageLocationDto dto = new StorageLocationDto();
        dto.setId(entity.getId());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setAddress(entity.getAddress());
        return dto;
    }
}
