package com.bt.product.service;

import com.bt.product.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductService {
    Page<Product> searchProducts(String keyword, Pageable pageable);

    Product save(Product product);

    Optional<Product> findById(Long id);

    void deleteById(Long id);
}
