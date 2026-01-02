package com.shivangp0208.projects.customer_manager.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CustomerDTO {
    private Long customerId;
    private String customerName;
    private Integer customerTier;
}
