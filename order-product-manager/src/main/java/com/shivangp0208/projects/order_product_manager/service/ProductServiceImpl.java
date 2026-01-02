package com.shivangp0208.projects.order_product_manager.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.github.dozermapper.core.Mapper;
import com.shivangp0208.projects.order_product_manager.domain.Product;
import com.shivangp0208.projects.order_product_manager.models.ProductDTO;
import com.shivangp0208.projects.order_product_manager.repository.ProductRepository;
import com.shivangp0208.projects.order_product_manager.web.exception.ProductNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final Mapper mapper;

    @Override
    public Page<ProductDTO> getAllProducts(Pageable pageReq) {
        log.info("getAllProducts: fetching all products from repo");

        Page<ProductDTO> productDetails = productRepository
                .findAll(pageReq)
                .map(product -> mapper.map(product, ProductDTO.class));

        return productDetails;
    }

    @Override
    public ProductDTO getOneProductById(Long productId) {
        log.info("getOneProductById: fetching product detail by id " + productId);

        Optional<Product> productOptional = productRepository.findById(productId);

        productOptional.orElseThrow(() -> {
            log.error("getOneProductById: invalid product id, unable to find product detail by given id");
            return new ProductNotFoundException("PRODUCT_NOT_FOUND", productId);
        });

        log.debug("getOneProductById: found product detail with given id " + productId);
        ProductDTO productDeatil = productOptional
                .map(product -> mapper.map(product, ProductDTO.class)).get();

        return productDeatil;
    }

    @Override
    public ProductDTO updateProductById(Long productId, ProductDTO productDTO) {
        log.debug("updateProductById: updating product detail with given id " + productId);
        log.debug("updateProductById: updating product with given detial " + productDTO);

        Optional<Product> productOptional = productRepository.findById(productId);

        productOptional.orElseThrow(() -> {
            log.error("updateProductById: invalid product id, unable to find product detail by given id");
            return new ProductNotFoundException("PRODUCT_NOT_FOUND", productId);
        });

        Product updatedProduct = mapper.map(productDTO, Product.class);

        productRepository.save(updatedProduct);

        return mapper.map(updatedProduct, ProductDTO.class);
    }

    @Override
    public void deleteProductById(Long productId) {
        log.debug("deleteProductById: deleting product detail with id " + productId);

        Optional<Product> productOptional = productRepository.findById(productId);

        productOptional.orElseThrow(() -> {
            log.error("deleteProductById: invalid product id, unable to find product detail by given id");
            return new ProductNotFoundException("PRODUCT_NOT_FOUND", productId);
        });

        productRepository.deleteById(productId);
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        log.debug("createProduct: creating new product with given product detail" + productDTO);

        ProductDTO newProduct = mapper.map(productDTO, ProductDTO.class);

        return newProduct;
    }

}
