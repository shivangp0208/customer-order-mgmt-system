package com.shivangp0208.projects.order_product_manager.service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.shivangp0208.projects.order_product_manager.domain.OrderLine;
import com.shivangp0208.projects.order_product_manager.models.CustomerDTO;
import com.shivangp0208.projects.order_product_manager.web.exception.CustomerNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.dozermapper.core.Mapper;
import com.shivangp0208.projects.order_product_manager.domain.Order;
import com.shivangp0208.projects.order_product_manager.models.OrderDTO;
import com.shivangp0208.projects.order_product_manager.repository.OrderRepository;
import com.shivangp0208.projects.order_product_manager.repository.ProductRepository;
import com.shivangp0208.projects.order_product_manager.web.exception.OrderNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final Mapper mapper;
    private final FeignClientService feignClientService;

    @Override
    public Page<OrderDTO> getAllOrders(Long customerId, Pageable pageable, LocalDate afterDate, String category) {
        log.info("getAllOrders: fetching all product detail from repo");

        CustomerDTO customer = getOneCustomerById(customerId);

        if (afterDate != null) {
            log.debug("getAllOrders: after date from req params = " + afterDate);
            Page<OrderDTO> orderDtoList = orderRepository
                    .findByOrderDateAfterAndCustomerId(afterDate, customerId, pageable)
                    .map(order -> {
                        OrderDTO orderDTO = mapper.map(order, OrderDTO.class);
                        orderDTO.setCustomer(customer);
                        return orderDTO;
                    });

            if (category != null) {
                log.debug("getAllOrders: category from req params = " + category);
                List<OrderDTO> resultOrderList = orderDtoList.getContent()
                        .stream()
                        .filter(orderDTO -> orderDTO.getOrderLines()
                                .stream()
                                .anyMatch(orderLineDTO -> orderLineDTO
                                        .getProduct()
                                        .getProductCategory()
                                        .equals(category)))
                        .toList();

                return new PageImpl<OrderDTO>(resultOrderList, pageable, resultOrderList.size());
            }
            return orderDtoList;
        }
        Page<OrderDTO> orderDTOPage = orderRepository
                .findByCustomerId(customerId, pageable)
                .map(order -> {
                    OrderDTO orderDTO = mapper.map(order, OrderDTO.class);
                    orderDTO.setCustomer(customer);
                    return orderDTO;
                });

        if (category != null) {
            log.debug("getAllOrders: category from req params = " + category);
            List<OrderDTO> resultOrderList = orderDTOPage
                    .getContent().stream()
                    .filter(orderDto -> orderDto.getOrderLines()
                            .stream()
                            .anyMatch(orderLineDTO -> orderLineDTO
                                    .getProduct()
                                    .getProductCategory()
                                    .equals(category)))
                    .toList();

            return new PageImpl<OrderDTO>(resultOrderList, pageable, resultOrderList.size());
        }

        log.debug("getAllOrders: after assigning customer to each orderDto");
        orderDTOPage.forEach(orderDTO -> log.debug("getAllOrders: " + orderDTO));

        return orderDTOPage;
    }

    @Override
    @Transactional
    public OrderDTO addNewOrder(Long customerId, OrderDTO orderDTO) {
        log.info("addNewOrder: saving new order with detail =" + orderDTO);

        Order newOrder = mapper
                .map(orderDTO, Order.class);
        newOrder.setCustomerId(customerId);
        newOrder.getOrderLines()
                .forEach(orderLine -> orderLine.setOrder(newOrder));
        newOrder.getOrderLines().forEach(orderLine -> {
            productRepository.save(orderLine.getProduct());
        });

        log.debug("addNewOrder: new order detail = " + newOrder);
        Order savedOrder = orderRepository.save(newOrder);
        log.debug("addNewOrder: saved order detail = " + savedOrder);

        return mapper.map(savedOrder, OrderDTO.class);
    }

    @Override
    public OrderDTO getOneOrderById(Long customerId, Long orderId) {
        log.info("getOneOrderById: fetch one order by given id " + orderId);

        Optional<Order> orderOptional = orderRepository.findById(orderId);

        orderOptional.orElseThrow(() -> {
            log.error("getOneOrderById: invalid order id, unable to find order with id  " + orderId);
            return new OrderNotFoundException("ORDER_NOT_FOUND", orderId);
        });

        if (!orderOptional.get().getCustomerId().equals(customerId)) {
            log.error("getOneOrderById: invalid order id, unable to find order with id  " + orderId);
            throw new OrderNotFoundException("ORDER_NOT_FOUND", orderId);
        }

        log.debug("getOneOrderById: order found successfully with id " + orderId);
        OrderDTO fetchedOrder = mapper.map(orderOptional.get(), OrderDTO.class);
        fetchedOrder.setCustomer(getOneCustomerById(customerId));

        return fetchedOrder;
    }

    @Override
    public OrderDTO updateOrderStatusById(Long customerId, Long orderId, String orderStatus) {
        log.info("updateOrderStatusById: fetch one order by given id " + orderId);

        Optional<Order> orderOptional = orderRepository.findById(orderId);

        orderOptional.orElseThrow(() -> {
            log.error("updateOrderStatusById: invalid order id, unable to find order with id  " + orderId);
            return new OrderNotFoundException("ORDER_NOT_FOUND", orderId);
        });

        if (!orderOptional.get().getCustomerId().equals(customerId)) {
            log.error("getOneOrderById: invalid order id, unable to find order with id  " + orderId);
            throw new OrderNotFoundException("ORDER_NOT_FOUND", orderId);
        }

        log.debug("updateOrderStatusById: order found successfully with id " + orderId);
        orderOptional.get().setOrderStatus(orderStatus);
        log.debug("updateOrderStatusById: order status setted successfully " + orderOptional.get().getOrderStatus());

        Order savedOrder = orderRepository.save(orderOptional.get());
        log.debug("updateOrderStatusById: saved order with status " + savedOrder.getOrderStatus());

        return mapper
                .map(savedOrder, OrderDTO.class);
    }

    @Override
    public List<OrderDTO> getAllRecentOrders(Long customerId, Pageable pageable, Integer recentOrderCount,
            String category) {

        log.info("getAllRecentOrders: fecthing last " + recentOrderCount + " orders from repo");
        CustomerDTO customer = getOneCustomerById(customerId);
        List<OrderDTO> lastOrderList = orderRepository
                .findByCustomerIdOrderByOrderIdDesc(customerId, pageable)
                .stream()
                .map(order -> mapper.map(order, OrderDTO.class))
                .collect(ArrayList<OrderDTO>::new,
                        (list, orderDto) -> orderDto.setCustomer(customer),
                        List::addAll);

        if (category != null) {
            log.debug("getAllRecentOrders: category is not null filtering out category = " + category);
            List<OrderDTO> lastOrderListByCategory = lastOrderList
                    .stream()
                    .filter(orderDto -> orderDto
                            .getOrderLines()
                            .stream()
                            .anyMatch(orderLine -> category.equals(orderLine
                                    .getProduct()
                                    .getProductCategory())))
                    .collect(ArrayList<OrderDTO>::new,
                            (list, orderDto) -> orderDto.setCustomer(customer),
                            List::addAll);

            return lastOrderListByCategory;
        }

        log.debug("getAllRecentOrders: list of last " + recentOrderCount + " orders from repo = ");
        lastOrderList.forEach(orderDto -> log.debug(orderDto.toString()));

        return lastOrderList;
    }

    @Override
    public Map<Long, Integer> getOrderCountByOrderId() {
        log.info("getOrderCountByOrderId: fetching all order's count mapped to order id");
        return orderRepository
                .findAll()
                .stream()
                .collect(Collectors.toMap(Order::getOrderId, order -> order.getOrderLines()
                        .stream()
                        .map(OrderLine::getQuantity)
                        .reduce(0, Integer::sum)));
    }

    @Override
    public Map<Long, List<OrderDTO>> getAllOrdersGroupedByCustomer() {
        log.info("getAllOrdersGroupedByCustomer: fetching all order's list grouped by customer");
        Stream<OrderDTO> orderDTOStream = orderRepository
                .findAll()
                .stream()
                .map(order -> mapper.map(order, OrderDTO.class));

        return orderDTOStream.collect(Collectors.groupingBy((order) -> order.getCustomer().getCustomerId()));
    }

    public CustomerDTO getOneCustomerById(Long customerId) {
        log.info("getOneCustomerById: open feign client calling customer service to get customer");
        ResponseEntity<CustomerDTO> customerResponse = feignClientService.getOneCustomer(customerId);

        if (!customerResponse.hasBody()) {
            throw new CustomerNotFoundException("CUSTOMER_NOT_FOUND", customerId);
        }
        log.debug("getOneCustomerById: success getting customer = " + customerResponse.getBody());
        return customerResponse.getBody();
    }

}
