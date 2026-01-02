package com.shivangp0208.projects.order_product_manager.web.exception;

import lombok.Getter;

@Getter
public class ProductNotFoundException extends RuntimeException {

    private Long productId;

    public ProductNotFoundException(String msg, Long productId) {
        super(msg);
        this.productId = productId;
    }
}
