package com.shivangp0208.projects.customer_manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.dozermapper.core.DozerBeanMapperBuilder;
import com.github.dozermapper.core.Mapper;

@Configuration
public class MapperConfig {

    @Bean
    public Mapper provideMapper() {
        return DozerBeanMapperBuilder.buildDefault();
    }
}
