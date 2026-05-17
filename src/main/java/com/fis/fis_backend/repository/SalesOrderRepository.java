package com.fis.fis_backend.repository;

import com.fis.fis_backend.dto.DailyRevenueDto;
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
}
