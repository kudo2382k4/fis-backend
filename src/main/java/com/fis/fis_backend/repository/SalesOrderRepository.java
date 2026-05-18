package com.fis.fis_backend.repository;

import com.fis.fis_backend.dto.DailyRevenueDto;
import com.fis.fis_backend.dto.RecentOrderDto;
import com.fis.fis_backend.dto.TopCustomerDto;
import com.fis.fis_backend.dto.TopSellingProductDto;
import com.fis.fis_backend.entity.SalesOrder;
import com.fis.fis_backend.entity.SalesOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface SalesOrderRepository extends JpaRepository<SalesOrder, UUID> {
    List<SalesOrder> findByStatus(SalesOrderStatus status);
    List<SalesOrder> findByCustomerId(UUID customerId);

    @Query("""
            SELECT new com.fis.fis_backend.dto.DailyRevenueDto(
                CAST(o.createdAt AS localdate),
                COUNT(o),
                SUM(o.totalAmount)
            )
            FROM SalesOrder o
            WHERE o.status = 'COMPLETED'
              AND CAST(o.createdAt AS localdate) BETWEEN :from AND :to
            GROUP BY CAST(o.createdAt AS localdate)
            ORDER BY CAST(o.createdAt AS localdate)
            """)
    List<DailyRevenueDto> findDailyRevenue(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
            SELECT new com.fis.fis_backend.dto.TopSellingProductDto(
                i.variant.product.name,
                i.variant.sku,
                i.variant.color,
                i.variant.size,
                SUM(i.quantity),
                SUM(i.subtotal)
            )
            FROM SalesOrderItem i
            WHERE i.order.status = 'COMPLETED'
              AND CAST(i.order.createdAt AS localdate) BETWEEN :from AND :to
            GROUP BY i.variant.product.name, i.variant.sku, i.variant.color, i.variant.size
            ORDER BY SUM(i.quantity) DESC
            """)
    List<TopSellingProductDto> findTopSellingProducts(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
            SELECT new com.fis.fis_backend.dto.RecentOrderDto(
                o.id,
                o.customer.fullName,
                o.customer.phoneNumber,
                CAST(o.status AS string),
                o.totalAmount,
                o.createdAt
            )
            FROM SalesOrder o
            ORDER BY o.createdAt DESC
            """)
    List<RecentOrderDto> findRecentOrders();

    @Query("""
            SELECT new com.fis.fis_backend.dto.TopCustomerDto(
                o.customer.id,
                o.customer.fullName,
                o.customer.phoneNumber,
                COUNT(o),
                SUM(o.totalAmount)
            )
            FROM SalesOrder o
            WHERE o.status = 'COMPLETED'
            GROUP BY o.customer.id, o.customer.fullName, o.customer.phoneNumber
            ORDER BY SUM(o.totalAmount) DESC
            """)
    List<TopCustomerDto> findTopCustomers();
}
