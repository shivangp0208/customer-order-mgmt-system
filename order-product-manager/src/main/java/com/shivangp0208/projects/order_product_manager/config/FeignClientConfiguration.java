package com.shivangp0208.projects.order_product_manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.Client;
import feign.codec.ErrorDecoder;
import feign.okhttp.OkHttpClient;

@Configuration
public class FeignClientConfiguration {

    @Bean
    public ErrorDecoder customFeignDecoder() {
        return new RetrieveMessageErrorDecoder();
    }

    @Bean
    public Client feignClient() {
        return new OkHttpClient();
    }
}
