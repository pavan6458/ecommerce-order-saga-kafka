package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.CreateInventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockAdjustmentRequest;
import com.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(@Valid @RequestBody CreateInventoryRequest request) {
        InventoryResponse inventory = inventoryService.createInventory(request);
        return ResponseEntity.created(URI.create("/api/v1/inventory/" + inventory.offerId())).body(inventory);
    }

    @GetMapping("/{offerId}")
    public ResponseEntity<InventoryResponse> getByOfferId(@PathVariable UUID offerId) {
        return ResponseEntity.ok(inventoryService.getByOfferId(offerId));
    }

    /** Every seller's stock for one product. */
    @GetMapping
    public ResponseEntity<List<InventoryResponse>> listByProductId(@RequestParam String productId) {
        return ResponseEntity.ok(inventoryService.listByProductId(productId));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>> listLowStock() {
        return ResponseEntity.ok(inventoryService.listLowStock());
    }

    @PostMapping("/{offerId}/stock/increase")
    public ResponseEntity<InventoryResponse> increaseStock(
            @PathVariable UUID offerId,
            @Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.ok(inventoryService.increaseStock(offerId, request.quantity()));
    }

    @PostMapping("/{offerId}/stock/decrease")
    public ResponseEntity<InventoryResponse> decreaseStock(
            @PathVariable UUID offerId,
            @Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.ok(inventoryService.decreaseStock(offerId, request.quantity()));
    }
}
