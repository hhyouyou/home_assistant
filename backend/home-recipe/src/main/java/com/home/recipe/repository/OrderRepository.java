package com.home.recipe.repository;

import com.home.recipe.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);

    @Query(value = "SELECT * FROM orders WHERE DATE(created_at) = CURRENT_DATE", nativeQuery = true)
    List<Order> findTodayOrders();

    @Query(value = "SELECT * FROM orders WHERE DATE(created_at) = CURRENT_DATE AND status = :status", nativeQuery = true)
    List<Order> findTodayOrdersByStatus(@Param("status") String status);

    @Query(value = "SELECT COUNT(*) FROM orders WHERE DATE(created_at) = CURRENT_DATE", nativeQuery = true)
    long countTodayOrders();

    @Query(value = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE DATE(created_at) = CURRENT_DATE AND status != 'CANCELLED'", nativeQuery = true)
    Long sumTodayRevenue();

    boolean existsByOrderNo(String orderNo);
}
