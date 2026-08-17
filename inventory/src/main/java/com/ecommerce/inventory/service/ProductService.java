package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.ProductNotFoundException;
import com.ecommerce.inventory.dto.CreateProductRequest;
import com.ecommerce.inventory.dto.ProductResponse;
import com.ecommerce.inventory.dto.UpdateProductRequest;
import com.ecommerce.inventory.entity.Product;
import com.ecommerce.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        return ProductResponse.from(create(
                request.sku(), request.name(), request.description(), request.price()));
    }

    @Transactional
    Product findOrCreateBySku(String sku, String name, String description, BigDecimal price) {
        return productRepository.findBySku(sku)
                .orElseGet(() -> create(sku, name, description, price));
    }

    private Product create(String sku, String name, String description, BigDecimal price) {
        Product product = new Product();
        product.setId(generateProductId());
        product.setSku(sku);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setActive(true);

        return productRepository.save(product);
    }

    private String generateProductId() {
        return "PRD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id) {
        return ProductResponse.from(getEntryOrThrow(id));
    }

    @Transactional
    public ProductResponse updateProduct(UUID id, UpdateProductRequest request) {
        Product product = getEntryOrThrow(id);

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @Transactional
    public ProductResponse activate(UUID id) {
        Product product = getEntryOrThrow(id);
        product.setActive(true);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse deactivate(UUID id) {
        Product product = getEntryOrThrow(id);
        product.setActive(false);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    Product getEntryOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
