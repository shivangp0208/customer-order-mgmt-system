package com.shivangp0208.projects.order_product_manager.web.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomizedErrorResponse handleProductNotFoundException(ProductNotFoundException ex) {
        log.debug("handleProductNotFoundException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(),
                "Unable to find product detail with id " + ex.getProductId());
    }

    @ExceptionHandler(value = OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomizedErrorResponse handleOrderNotFoundException(OrderNotFoundException ex) {
        log.debug("handleOrderNotFoundException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(),
                "Unable to find order detail with id " + ex.getOrderId());
    }

    @ExceptionHandler(value = CustomerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomizedErrorResponse handleCustomerNotFoundException(CustomerNotFoundException ex) {
        log.debug("handleCustomerNotFoundException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(),
                "Unable to find customer detail with id " + ex.getCustomerId());
    }

    @ExceptionHandler(value = UnauthorizedAccessException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public CustomizedErrorResponse handleUnauthorizedAccessException(UnauthorizedAccessException ex) {
        log.debug("handleUnauthorizedAccessException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.UNAUTHORIZED.value(),
                "UNAUTHORIZED_REQUEST", ex.getMessage());
    }
}
