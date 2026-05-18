package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.*;
import com.fis.fis_backend.entity.InventoryTransaction;
import com.fis.fis_backend.entity.ProductVariant;
import com.fis.fis_backend.entity.TransactionType;
import com.fis.fis_backend.repository.InventoryTransactionRepository;
import com.fis.fis_backend.repository.ProductVariantRepository;
import com.fis.fis_backend.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private final SalesOrderRepository salesOrderRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryTransactionRepository transactionRepository;

    public List<DailyRevenueDto> getDailyRevenue(LocalDate from, LocalDate to) {
        return salesOrderRepository.findDailyRevenue(from, to);
    }

    public List<LowStockAlertDto> getLowStockAlerts() {
        return variantRepository.findLowStockVariants().stream().map(v -> new LowStockAlertDto(
                v.getId(),
                v.getSku(),
                v.getProduct() != null ? v.getProduct().getName() : "N/A",
                v.getColor(),
                v.getSize(),
                v.getAvailableStock(),
                v.getLowStockThreshold()
        )).collect(Collectors.toList());
    }

    public List<StockMovementSummaryDto> getStockMovementSummary(LocalDate from, LocalDate to) {
        // Lấy toàn bộ transactions trong khoảng ngày
        List<InventoryTransaction> allTx = transactionRepository.findAll().stream()
                .filter(tx -> {
                    LocalDate txDate = tx.getCreatedAt().toLocalDate();
                    return !txDate.isBefore(from) && !txDate.isAfter(to);
                }).collect(Collectors.toList());

        // Nhóm theo Variant
        Map<UUID, List<InventoryTransaction>> byVariant = allTx.stream()
                .collect(Collectors.groupingBy(tx -> tx.getVariant().getId()));

        return byVariant.entrySet().stream().map(entry -> {
            List<InventoryTransaction> txList = entry.getValue();
            InventoryTransaction first = txList.get(0);
            ProductVariant variant = first.getVariant();

            int totalIn = txList.stream()
                    .filter(tx -> tx.getTransactionType() == TransactionType.IN)
                    .mapToInt(InventoryTransaction::getQuantityChanged).sum();

            int totalOut = txList.stream()
                    .filter(tx -> tx.getTransactionType() == TransactionType.OUT)
                    .mapToInt(tx -> Math.abs(tx.getQuantityChanged())).sum();

            int netChange = totalIn - totalOut;

            BigDecimal estimatedRevenue = variant.getPrice() != null
                    ? variant.getPrice().multiply(BigDecimal.valueOf(totalOut))
                    : BigDecimal.ZERO;

            return new StockMovementSummaryDto(
                    variant.getSku(),
                    variant.getProduct() != null ? variant.getProduct().getName() : "N/A",
                    totalIn,
                    totalOut,
                    netChange,
                    estimatedRevenue
            );
        }).collect(Collectors.toList());
    }

    public List<TopSellingProductDto> getTopSellingProducts(LocalDate from, LocalDate to, int limit) {
        return salesOrderRepository.findTopSellingProducts(from, to)
                .stream().limit(limit).collect(Collectors.toList());
    }

    public List<RecentOrderDto> getRecentOrders(int limit) {
        return salesOrderRepository.findRecentOrders()
                .stream().limit(limit).collect(Collectors.toList());
    }

    public List<TopCustomerDto> getTopCustomers(int limit) {
        return salesOrderRepository.findTopCustomers()
                .stream().limit(limit).collect(Collectors.toList());
    }
}

