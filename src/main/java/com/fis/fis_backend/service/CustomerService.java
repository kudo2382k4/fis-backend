package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.CustomerDto;
import com.fis.fis_backend.entity.Customer;
import com.fis.fis_backend.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    public List<CustomerDto> getAll() {
        return repository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public CustomerDto getById(UUID id) {
        Customer entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        return mapToDto(entity);
    }

    public CustomerDto getByPhone(String phone) {
        Customer entity = repository.findByPhoneNumber(phone).orElseThrow(() -> new RuntimeException("Not found"));
        return mapToDto(entity);
    }

    public CustomerDto create(CustomerDto dto) {
        if (repository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }
        Customer entity = new Customer();
        entity.setFullName(dto.getFullName());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setAddress(dto.getAddress());
        return mapToDto(repository.save(entity));
    }

    public CustomerDto update(UUID id, CustomerDto dto) {
        Customer entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        entity.setFullName(dto.getFullName());
        entity.setAddress(dto.getAddress());
        return mapToDto(repository.save(entity));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }

    private CustomerDto mapToDto(Customer entity) {
        CustomerDto dto = new CustomerDto();
        dto.setId(entity.getId());
        dto.setFullName(entity.getFullName());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setAddress(entity.getAddress());
        return dto;
    }
}
