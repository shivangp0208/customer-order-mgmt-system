package com.shivangp0208.projects.customer_manager.config;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;
import com.shivangp0208.projects.customer_manager.domain.CustomerIdentities;
import com.shivangp0208.projects.customer_manager.repository.CustomerIdentitiesRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class RequestSignupInterceptor implements HandlerInterceptor {

    private final CustomerIdentitiesRepository customerIdentitiesRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        log.info("RequestSignupInterceptor: authenticating request with path info = " + request.getPathInfo());
        log.info("RequestSignupInterceptor: authenticating request with servlet path = " + request.getServletPath());

        log.debug(
                "RequestSignupInterceptor: fetching the user id related to sub claim of the token recived from gateway");
        @Nullable
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken token) {
            log.debug("RequestSignupInterceptor: token from api gateway = " + token);
            if (token.isAuthenticated()) {
                log.debug("RequestSignupInterceptor: token is authenticated valid token received");
                String subject = token.getToken().getSubject();

                Optional<CustomerIdentities> customerIdentity = customerIdentitiesRepository.findByProviderSub(subject);

                customerIdentity.ifPresent(customer -> {
                    log.info("RequestSignupInterceptor: request invalid as user already have an account");

                    throw new RuntimeException("customer already present with given sub claim = " + subject
                            + " with user id = " + customer.getCustomerId());
                });

            } else {
                log.error("RequestSignupInterceptor: invalid token, token is not authenticated");
                throw new InvalidBearerTokenException("give token " + token + " is invalid");
            }
        }
        return true;
    }
}
