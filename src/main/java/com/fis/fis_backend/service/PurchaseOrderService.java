package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.*;
import com.fis.fis_backend.entity.*;
import com.fis.fis_backend.exception.BusinessException;
import com.fis.fis_backend.exception.ResourceNotFoundException;
import com.fis.fis_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierRepository supplierRepository;
    private final ProductVariantRepository variantRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final StockLevelRepository stockLevelRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public PurchaseOrderResponse createPO(PurchaseOrderRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        PurchaseOrder po = new PurchaseOrder();
        po.setSupplier(supplier);
        po.setCreatedBy(user);
        po.setStatus(PurchaseOrderStatus.PENDING);
        po.setNotes(request.getNotes());
        po.setExpectedDate(request.getExpectedDate());
        PurchaseOrder savedPo = purchaseOrderRepository.save(po);

        BigDecimal total = BigDecimal.ZERO;
        for (PurchaseOrderItemRequest itemReq : request.getItems()) {
            ProductVariant variant = variantRepository.findById(itemReq.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Variant not found: " + itemReq.getVariantId()));
            StorageLocation location = storageLocationRepository.findById(itemReq.getStorageLocationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Storage location not found: " + itemReq.getStorageLocationId()));

            BigDecimal subtotal = itemReq.getUnitCost().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(subtotal);

            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setPo(savedPo);
            item.setVariant(variant);
            item.setStorageLocation(location);
            item.setQuantity(itemReq.getQuantity());
            item.setUnitCost(itemReq.getUnitCost());
            item.setSubtotal(subtotal);
            purchaseOrderItemRepository.save(item);
        }

        savedPo.setTotalAmount(total);
        purchaseOrderRepository.save(savedPo);

        return buildResponse(savedPo);
    }

    @Transactional
    public PurchaseOrderResponse receiveGoods(UUID poId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        PurchaseOrder po = purchaseOrderRepository.findById(poId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order not found"));

        if (po.getStatus() != PurchaseOrderStatus.PENDING) {
            throw new BusinessException("Only PENDING orders can be received. Current status: " + po.getStatus());
        }

        List<PurchaseOrderItem> items = purchaseOrderItemRepository.findByPoId(poId);

        for (PurchaseOrderItem item : items) {
            ProductVariant variant = item.getVariant();
            StorageLocation location = item.getStorageLocation();
            int qty = item.getQuantity();

            // Cộng thêm vào totalStock và availableStock
            variant.setTotalStock(variant.getTotalStock() + qty);
            variant.setAvailableStock(variant.getAvailableStock() + qty);
            variantRepository.save(variant);

            // Cộng vào StockLevel tại kho nhận hàng
            StockLevel stockLevel = stockLevelRepository
                    .findByVariantIdAndStorageLocationId(variant.getId(), location.getId())
                    .orElseGet(() -> {
                        StockLevel sl = new StockLevel();
                        sl.setVariant(variant);
                        sl.setStorageLocation(location);
                        sl.setQuantity(0);
                        return sl;
                    });
            stockLevel.setQuantity(stockLevel.getQuantity() + qty);
            stockLevelRepository.save(stockLevel);

            // Ghi Thẻ Kho IN
            InventoryTransaction tx = new InventoryTransaction();
            tx.setVariant(variant);
            tx.setStorageLocation(location);
            tx.setTransactionType(TransactionType.IN);
            tx.setQuantityChanged(qty);
            tx.setReferenceId("PO-" + poId);
            tx.setPerformedBy(user);
            transactionRepository.save(tx);
        }

        po.setStatus(PurchaseOrderStatus.RECEIVED);
        purchaseOrderRepository.save(po);

        return buildResponse(po);
    }

    @Transactional
    public PurchaseOrderResponse cancelPO(UUID poId) {
        PurchaseOrder po = purchaseOrderRepository.findById(poId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order not found"));

        if (po.getStatus() != PurchaseOrderStatus.PENDING) {
            throw new BusinessException("Only PENDING orders can be canceled. Current status: " + po.getStatus());
        }

        po.setStatus(PurchaseOrderStatus.CANCELED);
        purchaseOrderRepository.save(po);
        return buildResponse(po);
    }

    public List<PurchaseOrderResponse> getAllPOs() {
        return purchaseOrderRepository.findAll().stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    public PurchaseOrderResponse getPOById(UUID id) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order not found"));
        return buildResponse(po);
    }

    private PurchaseOrderResponse buildResponse(PurchaseOrder po) {
        PurchaseOrderResponse response = new PurchaseOrderResponse();
        response.setId(po.getId());
        response.setSupplierId(po.getSupplier().getId());
        response.setSupplierName(po.getSupplier().getName());
        response.setStatus(po.getStatus().name());
        response.setTotalAmount(po.getTotalAmount());
        response.setNotes(po.getNotes());
        response.setExpectedDate(po.getExpectedDate());
        response.setCreatedByEmail(po.getCreatedBy().getEmail());
        response.setCreatedAt(po.getCreatedAt());

        List<PurchaseOrderItem> items = purchaseOrderItemRepository.findByPoId(po.getId());
        List<PurchaseOrderItemResponse> itemResponses = items.stream().map(item -> {
            PurchaseOrderItemResponse ir = new PurchaseOrderItemResponse();
            ir.setId(item.getId());
            ir.setVariantId(item.getVariant().getId());
            ir.setVariantSku(item.getVariant().getSku());
            ir.setVariantColor(item.getVariant().getColor());
            ir.setVariantSize(item.getVariant().getSize());
            ir.setStorageLocationId(item.getStorageLocation().getId());
            ir.setStorageLocationName(item.getStorageLocation().getName());
            ir.setQuantity(item.getQuantity());
            ir.setUnitCost(item.getUnitCost());
            ir.setSubtotal(item.getSubtotal());
            return ir;
        }).collect(Collectors.toList());

        response.setItems(itemResponses);
        return response;
    }
}
