package com.shivangp0208.projects.order_product_manager.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.shivangp0208.projects.order_product_manager.models.ProductDTO;

public interface ProductService {
    public Page<ProductDTO> getAllProducts(Pageable pageReq);

    ProductDTO getOneProductById(Long productId);

    public ProductDTO updateProductById(Long productId, ProductDTO productDTO);

    public void deleteProductById(Long productId);

    public ProductDTO createProduct(ProductDTO productDTO);

}
