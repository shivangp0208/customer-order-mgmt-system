package com.shivangp0208.projects.customer_manager.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.shivangp0208.projects.customer_manager.repository.CustomerIdentitiesRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final CustomerIdentitiesRepository customerIdentitiesRepository;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RequestInterceptor(customerIdentitiesRepository))
                .excludeHttpMethods(HttpMethod.POST)
                .addPathPatterns("/api/v1/customers/*");
        registry.addInterceptor(new RequestSignupInterceptor(customerIdentitiesRepository))
                .includeHttpMethods(HttpMethod.POST)
                .addPathPatterns("/api/v1/customers");
    }

}
