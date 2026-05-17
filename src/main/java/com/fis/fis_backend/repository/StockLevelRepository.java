package com.fis.fis_backend.repository;

import com.fis.fis_backend.entity.StockLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockLevelRepository extends JpaRepository<StockLevel, UUID> {
    Optional<StockLevel> findByVariantIdAndStorageLocationId(UUID variantId, UUID storageLocationId);
    List<StockLevel> findByVariantId(UUID variantId);
    List<StockLevel> findByStorageLocationId(UUID storageLocationId);
}
