package com.shivangp0208.projects.order_product_manager.config;

import com.github.dozermapper.core.DozerBeanMapperBuilder;

import com.github.dozermapper.core.Mapper;
import com.github.dozermapper.core.loader.api.BeanMappingBuilder;
import com.shivangp0208.projects.order_product_manager.domain.Order;
import com.shivangp0208.projects.order_product_manager.models.OrderDTO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {

    @Bean
    public Mapper provideMapper() {
        return DozerBeanMapperBuilder.
                create()
                .withMappingBuilder(new BeanMappingBuilder() {
                    @Override
                    protected void configure() {
                        mapping(Order.class, OrderDTO.class)
                                .fields("customerId","customer.customerId");
                    }
                })
                .build();
    }
}