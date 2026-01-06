package com.shivangp0208.projects.order_product_manager.web.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shivangp0208.projects.order_product_manager.config.PaginationProperties;
import com.shivangp0208.projects.order_product_manager.models.CustomerDTO;
import com.shivangp0208.projects.order_product_manager.models.OrderDTO;
import com.shivangp0208.projects.order_product_manager.service.FeignClientService;
import com.shivangp0208.projects.order_product_manager.service.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaginationProperties paginationProperties;
    private final FeignClientService feignClientService;

    @GetMapping("/customers/{customerId}/orders")
    public ResponseEntity<Page<OrderDTO>> findAllOrders(
            @PathVariable(name = "customerId") Long customerId,
            @RequestParam(name = "afterOrderDate", required = false) LocalDate afterOrderDate,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "sortBy", required = false) String sortBy,
            @RequestParam(name = "isAscending", required = false) Boolean isAscending) {
        log.info("findAllOrders: GET request for finding all order details");

        log.debug("findAllOrders: path variable customerId = " + customerId);
        log.debug("findAllOrders: req params afterOrderDate = " + afterOrderDate);
        log.debug("findAllOrders: req params category = " + category);
        log.debug("findAllOrders: req params pageNumber = " + pageNumber);
        log.debug("findAllOrders: req params pageSize = " + pageSize);
        log.debug("findAllOrders: req params sortBy = " + sortBy);
        log.debug("findAllOrders: req params isAscending = " + isAscending);

        pageNumber = pageNumber == null ? paginationProperties.getDEFAULT_PAGE_NUMBER() : pageNumber;
        pageSize = pageSize == null ? paginationProperties.getDEFAULT_PAGE_SIZE() : pageSize;
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = paginationProperties.getORDER_DEFAULT_SORT_BY();
        }
        isAscending = isAscending == null ? paginationProperties.getDEFAULT_IS_ASCENDING() : isAscending;

        Sort sort = isAscending == true ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        return new ResponseEntity<Page<OrderDTO>>(
                orderService.getAllOrders(customerId, pageable, afterOrderDate, category),
                HttpStatus.OK);
    }

    @GetMapping("/customers/{customerId}/orders/recent")
    public List<OrderDTO> findAllRecentOrders(
            @PathVariable(name = "customerId") Long customerId,
            @RequestParam(name = "recentOrderCount", required = false, defaultValue = "3") Integer recentOrderCount,
            @RequestParam(name = "category", required = false) String category) {
        log.info("findAllRecentOrders: GET request for finding recent orders");

        log.info("findAllRecentOrders: path variable customerId = " + customerId);
        log.info("findAllRecentOrders: path variable recent order count = " + recentOrderCount);

        Pageable pageable = PageRequest.of(0, recentOrderCount);

        return orderService.getAllRecentOrders(customerId, pageable, recentOrderCount, category);

    }

    @GetMapping("/customers/{customerId}/orders/{orderId}")
    public OrderDTO findOneOrderById(@PathVariable Long customerId, @PathVariable Long orderId) {
        log.info("findOneOrderById: GET request for finding order detail by id");
        return orderService.getOneOrderById(customerId, orderId);
    }

    @PostMapping("/customers/{customerId}/orders")
    public OrderDTO saveNewOrder(@PathVariable Long customerId, @RequestBody OrderDTO orderDTO) {
        log.info("saveNewOrder: POST request for creating new order detail");
        return orderService.addNewOrder(customerId, orderDTO);
    }

    @RequestMapping(path = "/customers/{customerId}/orders/{orderId}", method = RequestMethod.PATCH)
    public OrderDTO updateOrderStatus(@PathVariable Long customerId, @PathVariable Long orderId,
            @RequestBody String orderStatus) {
        log.info("updateOrderStatus: PATCH request for updating order status");
        return orderService.updateOrderStatusById(customerId, orderId, orderStatus);
    }

    @GetMapping("/orders/product-count")
    public Map<Long, Integer> findOrderCountByOrderId() {
        log.info("findOrderCountByOrderId: GET request for data mapping order id and order's product count");
        return orderService.getOrderCountByOrderId();
    }

    @GetMapping("/orders/by-customer")
    public Map<Long, List<OrderDTO>> findAllOrdersGroupedByCustomer() {
        return orderService.getAllOrdersGroupedByCustomer();
    }

    @PatchMapping("/customers/{customerId}")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long customerId,
            @RequestBody CustomerDTO customerDTO) {
        return feignClientService.updateCustomerTier(customerId, customerDTO);
    }
}
