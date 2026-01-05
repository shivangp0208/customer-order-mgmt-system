package com.shivangp0208.projects.order_product_manager.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;

import com.shivangp0208.projects.order_product_manager.web.exception.UnauthorizedAccessException;

import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RetrieveMessageErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        log.info("RetrieveMessageErrorDecoder: decoding message using ErrorDecoder for exception handling");

        HttpStatus status = HttpStatus.valueOf(response.status());
        log.debug("RetrieveMessageErrorDecoder: Http status received = " + status);

        String responseBody = extractResponseBody(response);
        log.debug("RetrieveMessageErrorDecoder: responseBody received = " + responseBody);

        String[] jsonKeyValue = responseBody.split("\\:");
        String errorMessage = jsonKeyValue[jsonKeyValue.length - 1].replaceAll("\"", "");
        log.debug("RetrieveMessageErrorDecoder: error message = " + errorMessage);

        switch (status) {
            case UNAUTHORIZED:
                return new UnauthorizedAccessException(errorMessage);
            case NOT_FOUND:
                return new ResourceNotFoundException(errorMessage);
            default:
                return new Exception("Unexpected error: " + errorMessage);
        }
    }

    private String extractResponseBody(Response response) {
        if (response.body() == null) {
            return "No response body";
        }

        try {
            return new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            log.error("Failed to read response body", ex);
            return "Error reading response body";
        }
    }
}
