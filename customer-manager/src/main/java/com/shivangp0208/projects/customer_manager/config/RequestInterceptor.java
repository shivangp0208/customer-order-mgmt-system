package com.shivangp0208.projects.customer_manager.config;

import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.actuate.endpoint.InvalidEndpointRequestException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import com.shivangp0208.projects.customer_manager.domain.CustomerIdentities;
import com.shivangp0208.projects.customer_manager.repository.CustomerIdentitiesRepository;
import com.shivangp0208.projects.customer_manager.web.exceptions.CustomerNotFoundException;
import com.shivangp0208.projects.customer_manager.web.exceptions.InvalidPathVariableException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class RequestInterceptor implements HandlerInterceptor {
    private final CustomerIdentitiesRepository customerIdentitiesRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        log.info("RequestInterceptor: authenticating request with path info = " + request.getPathInfo());
        log.info("RequestInterceptor: authenticating request with servlet path = " + request.getServletPath());

        Map<String, String> pathVariables = (Map<String, String>) request
                .getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        Long customerId;
        try {
            customerId = Long.parseLong(pathVariables.get("customerId"));
            log.debug("RequestInterceptor: customer id in path varaible = " + customerId);
        } catch (NumberFormatException e) {
            throw new InvalidPathVariableException(e.getMessage());
        }

        log.debug(
                "RequestInterceptor: fetching the user id related to sub claim of the token recived from gateway");
        @Nullable
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken token) {
            log.debug("RequestInterceptor: token from api gateway = " + token);
            if (token.isAuthenticated()) {
                log.debug("RequestInterceptor: token is authenticated valid token received");
                String subject = token.getToken().getSubject();

                Optional<CustomerIdentities> customerIdentity = customerIdentitiesRepository.findByProviderSub(subject);

                customerIdentity.ifPresentOrElse(customer -> {
                    log.debug(
                            "RequestInterceptor: received valid customer detail base on sub claim of token"
                                    + customerIdentity);
                    if (customer.getCustomerId() != customerId) {
                        log.error("RequestInterceptor: invalid request with customer id " + customerId
                                + " invalid token, or wrong request");
                        throw new InvalidEndpointRequestException("Invalid Request",
                                "You are not able to see the details of another user, your customer id is"
                                        + customer.getCustomerId());
                    }
                }, () -> {
                    log.error("addNewCustomer: customer identity not found from customer identity repository");
                    throw new CustomerNotFoundException("CUSTOMER_NOT_FOUND", customerId);
                });
            } else {
                log.error("RequestInterceptor: invalid token, token is not authenticated");
                throw new InvalidBearerTokenException("give token " + token + " is invalid");
            }
        }
        return true;
    }

}
