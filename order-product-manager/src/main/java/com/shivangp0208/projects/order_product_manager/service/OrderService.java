package com.shivangp0208.projects.order_product_manager.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.shivangp0208.projects.order_product_manager.models.OrderDTO;

public interface OrderService {
    public Page<OrderDTO> getAllOrders(Long customerId, Pageable pageable, LocalDate afterDate, String category);

    public OrderDTO addNewOrder(Long customerId, OrderDTO orderDTO);

    public OrderDTO getOneOrderById(Long customerId, Long orderId);

    public OrderDTO updateOrderStatusById(Long customerId, Long orderId, String orderStatus);

    public List<OrderDTO> getAllRecentOrders(Long customerId, Pageable pageable, Integer recentOrderCount,
            String category);

    public Map<Long, Integer> getOrderCountByOrderId();

    public Map<Long, List<OrderDTO>> getAllOrdersGroupedByCustomer();
}
