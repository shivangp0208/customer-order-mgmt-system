package com.shivangp0208.projects.customer_manager.web.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = CustomerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomizedErrorResponse handleCustomerNotFoundException(CustomerNotFoundException ex) {
        log.debug("handleCustomerNotFoundException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(),
                "Unable to find customer with id " + ex.getCustomerId());
    }

    @ExceptionHandler(value = InvalidBearerTokenException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomizedErrorResponse handleInvalidBearerTokenException(InvalidBearerTokenException ex) {
        log.debug("handleCustomerNotFoundException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(),
                "Inavlid token");
    }

    @ExceptionHandler(value = RuntimeException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CustomizedErrorResponse handleRuntimeException(RuntimeException ex) {
        log.debug("handleCustomerNotFoundException: handling exception in controller advice");

        return new CustomizedErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.getMessage(),
                ex.getLocalizedMessage());
    }
}
