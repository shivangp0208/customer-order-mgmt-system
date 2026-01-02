package com.shivangp0208.projects.order_product_manager.web.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.shivangp0208.projects.order_product_manager.config.PaginationProperties;
import com.shivangp0208.projects.order_product_manager.models.ProductDTO;
import com.shivangp0208.projects.order_product_manager.service.ProductService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Slf4j
@RestController
@RequestMapping("/api/v1/product/")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final PaginationProperties paginationProperties;

    @GetMapping
    public ResponseEntity<Page<ProductDTO>> findAllProduct(
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "sortBy", required = false) String sortBy,
            @RequestParam(name = "isAscending", required = false) Boolean isAscending) {
        log.info("findAllProduct: GET request for finding all product details");

        log.debug("findAllProduct: req params pageNumber = " + pageNumber);
        log.debug("findAllProduct: req params pageSize = " + pageSize);
        log.debug("findAllProduct: req params sortBy = " + sortBy);
        log.debug("findAllProduct: req params isAscending = " + isAscending);

        pageNumber = pageNumber == null ? paginationProperties.getDEFAULT_PAGE_NUMBER() : pageNumber;
        pageSize = pageSize == null ? paginationProperties.getDEFAULT_PAGE_SIZE() : pageSize;
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = paginationProperties.getPRODUCT_DEFAULT_SORT_BY();
        }
        isAscending = isAscending == null ? paginationProperties.getDEFAULT_IS_ASCENDING() : isAscending;

        Sort sort = isAscending == true ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        return new ResponseEntity<>(productService.getAllProducts(pageable), HttpStatus.OK);
    }

    @GetMapping("{productId}")
    public ResponseEntity<ProductDTO> findProductById(@PathVariable Long productId) {
        log.info("findProductById: GET request for finding product detail by id");
        return new ResponseEntity<>(productService.getOneProductById(productId), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO productDTO) {
        log.info("findProductById: POST request for adding new product detail");
        return new ResponseEntity<>(productService.createProduct(productDTO), HttpStatus.CREATED);
    }

    @PutMapping("{productId}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long productId, @RequestBody ProductDTO productDTO) {
        log.info("updateProduct: PUT request for updating product detail");
        return new ResponseEntity<>(productService.updateProductById(productId, productDTO), HttpStatus.CREATED);
    }

    @RequestMapping(path = "{productId}", method = RequestMethod.DELETE)
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long productId) {
        log.info("deleteProduct: DELETE request for deleting product detail");
        productService.deleteProductById(productId);
    }

}
