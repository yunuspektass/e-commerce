package com.example.e_commerce.repository;

import com.example.e_commerce.entity.Customer;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.entity.OrderStatus;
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
    
    Optional<Order> findByOrderCode(String orderCode);
    
    List<Order> findByCustomer(Customer customer);
    
    Page<Order> findByCustomer(Customer customer, Pageable pageable);
    
    List<Order> findByCustomerId(Long customerId);
    
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
    
    List<Order> findByStatus(OrderStatus status);
    
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    
    List<Order> findByCustomerAndStatus(Customer customer, OrderStatus status);
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items oi LEFT JOIN FETCH oi.product WHERE o.orderCode = :orderCode")
    Optional<Order> findByOrderCodeWithItems(@Param("orderCode") String orderCode);
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.customer.id = :customerId")
    List<Order> findByCustomerIdWithItems(@Param("customerId") Long customerId);
    
    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId AND o.orderCode = :orderCode")
    Optional<Order> findByCustomerIdAndOrderCode(@Param("customerId") Long customerId, @Param("orderCode") String orderCode);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);
    
    boolean existsByOrderCode(String orderCode);
}