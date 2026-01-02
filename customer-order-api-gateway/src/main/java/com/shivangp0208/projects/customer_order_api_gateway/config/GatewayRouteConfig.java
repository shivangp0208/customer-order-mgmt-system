package com.shivangp0208.projects.customer_order_api_gateway.config;

import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.*;
import static org.springframework.cloud.gateway.server.mvc.filter.TokenRelayFilterFunctions.tokenRelay;

@Configuration
@ConfigurationProperties(prefix = "hostname")
@Setter
public class GatewayRouteConfig {

    private String customerServiceHost;
    private String productOrderServiceHost;

    @Bean
    public RouterFunction<ServerResponse> customerRoutes() {
        return route("customer-service")
                .GET("/api/v1/customers", http(customerServiceHost))
                .GET("/api/v1/customers/*", http(customerServiceHost))
                .filter(tokenRelay())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> productOrderRoutes() {
        return route("product-order-service")
                .GET("/api/v1/customers/*/orders", http(productOrderServiceHost))
                .GET("/api/v1/customers/*/orders/*", http(productOrderServiceHost))
                .GET("/api/v1/customers/*/orders/recent", http(productOrderServiceHost))
                .GET("/api/v1/orders/product-count", http(productOrderServiceHost))
                .GET("/api/v1/orders/by-customer", http(productOrderServiceHost))
                .filter(tokenRelay())
                .build();
    }
}
