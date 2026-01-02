package com.shivangp0208.projects.order_product_manager.models;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ToString
public class CustomerDTO {
    private Long customerId;
    private String customerName;
    private Integer customerTier;
}
