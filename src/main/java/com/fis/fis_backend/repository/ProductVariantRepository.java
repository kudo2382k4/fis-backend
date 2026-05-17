package com.fis.fis_backend.repository;

import com.fis.fis_backend.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {
    boolean existsBySku(String sku);
    List<ProductVariant> findByProductId(UUID productId);

    @Query("SELECT v FROM ProductVariant v WHERE v.availableStock <= v.lowStockThreshold")
    List<ProductVariant> findLowStockVariants();
}
