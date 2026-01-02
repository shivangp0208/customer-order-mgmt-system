package com.shivangp0208.projects.customer_manager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(ignoreUnknownFields = true, prefix = "pagination")
@Getter
@Setter
public class PaginationProperties {

    private Integer DEFAULT_PAGE_NUMBER;
    private Integer DEFAULT_PAGE_SIZE;
    private String DEFAULT_SORT_BY;
    private Boolean DEFAULT_IS_ASCENDING;
}
