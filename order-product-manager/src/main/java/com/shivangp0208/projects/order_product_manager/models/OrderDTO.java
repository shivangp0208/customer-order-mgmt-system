package com.shivangp0208.projects.order_product_manager.models;

import java.time.LocalDate;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class OrderDTO {
    private Long orderId;
    private String orderStatus;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private Set<OrderLineDTO> orderLines;
    private CustomerDTO customer;
}
