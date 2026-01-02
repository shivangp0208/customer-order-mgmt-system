package com.shivangp0208.projects.order_product_manager.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shivangp0208.projects.order_product_manager.domain.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);

    Page<Order> findByOrderDateAfterAndCustomerId(
            LocalDate afterOrderDate,
            Long customerId,
            Pageable pageable);

    List<Order> findByCustomerIdOrderByOrderIdDesc(Long customerId, Pageable pageable);
}
