package com.ecommerce.orders.service;

import com.ecommerce.orders.dto.CatalogueProductResponse;
import com.ecommerce.orders.dto.messages.CatalogueUpdatedEvent;
import com.ecommerce.orders.entity.CatalogueProduct;
import com.ecommerce.orders.repository.CatalogueProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CatalogueProjectionService {

    private static final Logger log = LoggerFactory.getLogger(CatalogueProjectionService.class);

    private final CatalogueProductRepository catalogueProductRepository;

    public CatalogueProjectionService(CatalogueProductRepository catalogueProductRepository) {
        this.catalogueProductRepository = catalogueProductRepository;
    }

    @Transactional
    public void apply(CatalogueUpdatedEvent event) {
        for (CatalogueUpdatedEvent.CatalogueProduct incoming : event.products()) {
            CatalogueProduct product = catalogueProductRepository.findById(incoming.productId())
                    .orElseGet(CatalogueProduct::new);

            product.setProductId(incoming.productId());
            product.setSku(incoming.sku());
            product.setName(incoming.name());
            product.setPrice(incoming.price());
            product.setActive(incoming.active());

            catalogueProductRepository.save(product);
        }

        log.info("Catalogue projection updated with {} product(s) from batch {}",
                event.products().size(), event.batchId());
    }

    @Transactional(readOnly = true)
    public Optional<CatalogueProductResponse> findByProductId(String productId) {
        return catalogueProductRepository.findById(productId).map(CatalogueProductResponse::from);
    }

    @Transactional(readOnly = true)
    public Optional<CatalogueProductResponse> findBySku(String sku) {
        return catalogueProductRepository.findBySku(sku).map(CatalogueProductResponse::from);
    }

    @Transactional(readOnly = true)
    public List<CatalogueProductResponse> listActive() {
        return catalogueProductRepository.findByActiveTrue()
                .stream().map(CatalogueProductResponse::from).toList();
    }
}
