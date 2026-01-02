package com.shivangp0208.projects.order_product_manager.web.exception;

import lombok.Getter;

@Getter
public class OrderNotFoundException extends RuntimeException {

    private Long orderId;

    public OrderNotFoundException(String msg, Long orderId) {
        super(msg);
        this.orderId = orderId;
    }
}
