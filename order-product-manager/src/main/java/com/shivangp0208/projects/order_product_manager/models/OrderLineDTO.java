package com.shivangp0208.projects.order_product_manager.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class OrderLineDTO {
    private Long orderLineId;
    private ProductDTO product;
    private Integer quantity;
}
