package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.ProductRequest;
import com.fis.fis_backend.dto.ProductResponse;
import com.fis.fis_backend.dto.VariantRequest;
import com.fis.fis_backend.dto.VariantResponse;
import com.fis.fis_backend.entity.Category;
import com.fis.fis_backend.entity.Product;
import com.fis.fis_backend.entity.ProductVariant;
import com.fis.fis_backend.repository.CategoryRepository;
import com.fis.fis_backend.repository.ProductRepository;
import com.fis.fis_backend.repository.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public ProductResponse createProductWithVariants(ProductRequest request) {
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId()).orElse(null);
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        Product savedProduct = productRepository.save(product);

        List<ProductVariant> variants = request.getVariants().stream().map(vRequest -> {
            if (variantRepository.existsBySku(vRequest.getSku())) {
                throw new RuntimeException("SKU already exists: " + vRequest.getSku());
            }
            ProductVariant variant = new ProductVariant();
            variant.setProduct(savedProduct);
            variant.setSku(vRequest.getSku());
            variant.setColor(vRequest.getColor());
            variant.setSize(vRequest.getSize());
            variant.setPrice(vRequest.getPrice());
            variant.setCost(vRequest.getCost());
            variant.setLowStockThreshold(vRequest.getLowStockThreshold());
            variant.setImageUrl(vRequest.getImageUrl());
            variant.setTotalStock(0);
            variant.setAvailableStock(0);
            return variant;
        }).collect(Collectors.toList());

        List<ProductVariant> savedVariants = variantRepository.saveAll(variants);

        return mapToProductResponse(savedProduct, savedVariants);
    }

    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        List<ProductVariant> variants = variantRepository.findByProductId(product.getId());
        return mapToProductResponse(product, variants);
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream().map(p -> {
            List<ProductVariant> variants = variantRepository.findByProductId(p.getId());
            return mapToProductResponse(p, variants);
        }).collect(Collectors.toList());
    }

    @Transactional
    public ProductResponse updateProductWithVariants(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        // Cập nhật thông tin cơ bản
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        if (request.getCategoryId() != null) {
            categoryRepository.findById(request.getCategoryId()).ifPresent(product::setCategory);
        }
        productRepository.save(product);

        // Lấy danh sách biến thể hiện tại
        List<ProductVariant> existingVariants = variantRepository.findByProductId(id);

        // Xác định SKU mới từ request
        List<String> requestedSkus = request.getVariants().stream()
                .map(VariantRequest::getSku)
                .collect(Collectors.toList());

        // Xóa các biến thể không còn trong request
        existingVariants.stream()
                .filter(v -> !requestedSkus.contains(v.getSku()))
                .forEach(variantRepository::delete);

        // Cập nhật hoặc thêm mới biến thể
        for (VariantRequest vRequest : request.getVariants()) {
            ProductVariant variant = existingVariants.stream()
                    .filter(v -> v.getSku().equals(vRequest.getSku()))
                    .findFirst()
                    .orElseGet(() -> {
                        // SKU mới: kiểm tra trùng trước khi tạo
                        if (variantRepository.existsBySku(vRequest.getSku())) {
                            throw new RuntimeException("SKU already exists: " + vRequest.getSku());
                        }
                        ProductVariant nv = new ProductVariant();
                        nv.setProduct(product);
                        nv.setTotalStock(0);
                        nv.setAvailableStock(0);
                        return nv;
                    });
            variant.setSku(vRequest.getSku());
            variant.setColor(vRequest.getColor());
            variant.setSize(vRequest.getSize());
            variant.setPrice(vRequest.getPrice());
            variant.setCost(vRequest.getCost());
            variant.setLowStockThreshold(vRequest.getLowStockThreshold());
            variant.setImageUrl(vRequest.getImageUrl());
            variantRepository.save(variant);
        }

        List<ProductVariant> updatedVariants = variantRepository.findByProductId(id);
        return mapToProductResponse(product, updatedVariants);
    }

    private ProductResponse mapToProductResponse(Product product, List<ProductVariant> variants) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        if (product.getCategory() != null) {
            response.setCategoryId(product.getCategory().getId());
        }

        List<VariantResponse> variantResponses = variants.stream().map(v -> {
            VariantResponse vr = new VariantResponse();
            vr.setId(v.getId());
            vr.setSku(v.getSku());
            vr.setColor(v.getColor());
            vr.setSize(v.getSize());
            vr.setPrice(v.getPrice());
            vr.setCost(v.getCost());
            vr.setTotalStock(v.getTotalStock());
            vr.setAvailableStock(v.getAvailableStock());
            vr.setLowStockThreshold(v.getLowStockThreshold());
            vr.setImageUrl(v.getImageUrl());
            return vr;
        }).collect(Collectors.toList());

        response.setVariants(variantResponses);
        return response;
    }

    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
        // Xóa toàn bộ biến thể trước
        variantRepository.deleteAll(variantRepository.findByProductId(id));
        productRepository.delete(product);
    }
}
