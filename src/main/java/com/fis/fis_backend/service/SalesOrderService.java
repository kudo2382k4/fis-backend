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
public class SalesOrderService {

    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductVariantRepository variantRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final StockLevelRepository stockLevelRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public SalesOrderResponse createOrder(SalesOrderRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        SalesOrder order = new SalesOrder();
        order.setCustomer(customer);
        order.setCreatedBy(user);
        order.setStatus(SalesOrderStatus.PENDING);
        order.setNotes(request.getNotes());
        SalesOrder savedOrder = salesOrderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;

        for (SalesOrderItemRequest itemReq : request.getItems()) {
            ProductVariant variant = variantRepository.findById(itemReq.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Variant not found: " + itemReq.getVariantId()));
            StorageLocation location = storageLocationRepository.findById(itemReq.getStorageLocationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Storage location not found: " + itemReq.getStorageLocationId()));

            // Validate availableStock
            if (variant.getAvailableStock() < itemReq.getQuantity()) {
                throw new BusinessException("Insufficient available stock for SKU: " + variant.getSku()
                        + ". Available: " + variant.getAvailableStock() + ", Requested: " + itemReq.getQuantity());
            }

            // Hold Stock — trừ availableStock ngay khi tạo đơn PENDING
            variant.setAvailableStock(variant.getAvailableStock() - itemReq.getQuantity());
            variantRepository.save(variant);

            BigDecimal subtotal = itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(subtotal);

            SalesOrderItem item = new SalesOrderItem();
            item.setOrder(savedOrder);
            item.setVariant(variant);
            item.setStorageLocation(location);
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPrice(itemReq.getUnitPrice());
            item.setSubtotal(subtotal);
            salesOrderItemRepository.save(item);
        }

        savedOrder.setTotalAmount(total);
        salesOrderRepository.save(savedOrder);

        return buildResponse(savedOrder);
    }

    @Transactional
    public SalesOrderResponse processOrder(UUID orderId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != SalesOrderStatus.PENDING) {
            throw new BusinessException("Only PENDING orders can be processed. Current status: " + order.getStatus());
        }

        List<SalesOrderItem> items = salesOrderItemRepository.findByOrderId(orderId);

        for (SalesOrderItem item : items) {
            ProductVariant variant = item.getVariant();
            StorageLocation location = item.getStorageLocation();
            int qty = item.getQuantity();

            // Trừ totalStock (hàng rời kho thật sự)
            variant.setTotalStock(variant.getTotalStock() - qty);
            variantRepository.save(variant);

            // Trừ StockLevel tại kho cụ thể
            StockLevel stockLevel = stockLevelRepository.findByVariantIdAndStorageLocationId(variant.getId(), location.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stock level not found for variant " + variant.getSku() + " at location " + location.getName()));
            stockLevel.setQuantity(stockLevel.getQuantity() - qty);
            if (stockLevel.getQuantity() < 0) {
                throw new BusinessException("Not enough physical stock at location " + location.getName() + " for SKU: " + variant.getSku());
            }
            stockLevelRepository.save(stockLevel);

            // Ghi Thẻ Kho OUT
            InventoryTransaction tx = new InventoryTransaction();
            tx.setVariant(variant);
            tx.setStorageLocation(location);
            tx.setTransactionType(TransactionType.OUT);
            tx.setQuantityChanged(-qty);
            tx.setReferenceId("SO-" + orderId);
            tx.setPerformedBy(user);
            transactionRepository.save(tx);
        }

        order.setStatus(SalesOrderStatus.COMPLETED);
        salesOrderRepository.save(order);

        return buildResponse(order);
    }

    @Transactional
    public SalesOrderResponse cancelOrder(UUID orderId, String userEmail) {
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != SalesOrderStatus.PENDING) {
            throw new BusinessException("Only PENDING orders can be canceled. Current status: " + order.getStatus());
        }

        List<SalesOrderItem> items = salesOrderItemRepository.findByOrderId(orderId);

        for (SalesOrderItem item : items) {
            ProductVariant variant = item.getVariant();

            // Release Hold — hoàn trả availableStock
            variant.setAvailableStock(variant.getAvailableStock() + item.getQuantity());
            variantRepository.save(variant);
        }

        order.setStatus(SalesOrderStatus.CANCELED);
        salesOrderRepository.save(order);

        return buildResponse(order);
    }

    public List<SalesOrderResponse> getAllOrders() {
        return salesOrderRepository.findAll().stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
    }

    public SalesOrderResponse getOrderById(UUID id) {
        SalesOrder order = salesOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return buildResponse(order);
    }

    private SalesOrderResponse buildResponse(SalesOrder order) {
        SalesOrderResponse response = new SalesOrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomer().getId());
        response.setCustomerName(order.getCustomer().getFullName());
        response.setCustomerPhone(order.getCustomer().getPhoneNumber());
        response.setStatus(order.getStatus().name());
        response.setTotalAmount(order.getTotalAmount());
        response.setNotes(order.getNotes());
        response.setCreatedByEmail(order.getCreatedBy().getEmail());
        response.setCreatedAt(order.getCreatedAt());

        List<SalesOrderItem> items = salesOrderItemRepository.findByOrderId(order.getId());
        List<SalesOrderItemResponse> itemResponses = items.stream().map(item -> {
            SalesOrderItemResponse ir = new SalesOrderItemResponse();
            ir.setId(item.getId());
            ir.setVariantId(item.getVariant().getId());
            ir.setVariantSku(item.getVariant().getSku());
            ir.setVariantColor(item.getVariant().getColor());
            ir.setVariantSize(item.getVariant().getSize());
            ir.setStorageLocationId(item.getStorageLocation().getId());
            ir.setStorageLocationName(item.getStorageLocation().getName());
            ir.setQuantity(item.getQuantity());
            ir.setUnitPrice(item.getUnitPrice());
            ir.setSubtotal(item.getSubtotal());
            return ir;
        }).collect(Collectors.toList());

        response.setItems(itemResponses);
        return response;
    }
}
