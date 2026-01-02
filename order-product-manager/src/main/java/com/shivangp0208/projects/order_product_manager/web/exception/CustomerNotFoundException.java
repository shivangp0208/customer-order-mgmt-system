package com.shivangp0208.projects.order_product_manager.web.exception;

import lombok.Getter;

@Getter
public class CustomerNotFoundException extends RuntimeException {

    private Long customerId;

    public CustomerNotFoundException(String msg, Long customerId) {
        super(msg);
        this.customerId = customerId;
    }
}
