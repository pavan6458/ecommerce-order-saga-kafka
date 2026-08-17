package com.ecommerce.orders.controller;

import com.ecommerce.orders.dto.CatalogueProductResponse;
import com.ecommerce.orders.service.CatalogueProjectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalogue")
public class CatalogueController {

    private final CatalogueProjectionService catalogueProjectionService;

    public CatalogueController(CatalogueProjectionService catalogueProjectionService) {
        this.catalogueProjectionService = catalogueProjectionService;
    }

    @GetMapping
    public ResponseEntity<List<CatalogueProductResponse>> listActive() {
        return ResponseEntity.ok(catalogueProjectionService.listActive());
    }

    @GetMapping("/{productId}")
    public ResponseEntity<CatalogueProductResponse> getByProductId(@PathVariable String productId) {
        return catalogueProjectionService.findByProductId(productId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/by-sku/{sku}")
    public ResponseEntity<CatalogueProductResponse> getBySku(@PathVariable String sku) {
        return catalogueProjectionService.findBySku(sku)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
