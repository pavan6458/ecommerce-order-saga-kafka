package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.ProductNotFoundException;
import com.ecommerce.inventory.dto.CreateProductRequest;
import com.ecommerce.inventory.dto.ProductResponse;
import com.ecommerce.inventory.dto.UpdateProductRequest;
import com.ecommerce.inventory.entity.Product;
import com.ecommerce.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Owns creation and mutation of {@link Product} — what is sold, not how many are in stock.
 * Stock lives in {@code Inventory} and is managed by {@link InventoryService}.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {

        Product product = new Product();
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setActive(true);

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id) {
        return ProductResponse.from(getEntryOrThrow(id));
    }

    /** sku is deliberately not touched here — see {@link UpdateProductRequest}. */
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

    /** Package-visible: used by {@link InventoryService} to resolve the product an offer belongs to. */
    @Transactional(readOnly = true)
    Product getEntryOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
