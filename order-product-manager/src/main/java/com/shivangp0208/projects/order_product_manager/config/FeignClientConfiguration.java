package com.shivangp0208.projects.order_product_manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.codec.ErrorDecoder;

@Configuration
public class FeignClientConfiguration {

    @Bean
    public ErrorDecoder customFeignDecoder() {
        return new RetrieveMessageErrorDecoder();
    }
}
