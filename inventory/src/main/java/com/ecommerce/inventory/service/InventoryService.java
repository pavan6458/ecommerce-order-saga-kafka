package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.InactiveProductException;
import com.ecommerce.inventory.domain.InsufficientStockException;
import com.ecommerce.inventory.domain.InventoryNotFoundException;
import com.ecommerce.inventory.dto.CreateInventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.entity.Product;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Owns stock held per offer. The entity stays a plain data holder; the "never negative" and
 * "inactive products can't be decremented" invariants are enforced by the guarded conditional
 * UPDATE in {@link InventoryRepository}.
 */
@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductService productService;

    public InventoryService(InventoryRepository inventoryRepository, ProductService productService) {
        this.inventoryRepository = inventoryRepository;
        this.productService = productService;
    }

    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request) {
        Product product = productService.getEntryOrThrow(request.productId());

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setOfferId(request.offerId());
        inventory.setQuantity(request.quantity());
        inventory.setMinStockQuantity(request.minStockQuantity());

        Inventory saved = inventoryRepository.save(inventory);
        return InventoryResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public InventoryResponse getByOfferId(UUID offerId) {
        return InventoryResponse.from(getEntryOrThrow(offerId));
    }

    /** Every seller's stock for one product. */
    @Transactional(readOnly = true)
    public List<InventoryResponse> listByProductId(String productId) {
        return inventoryRepository.findByProductId(productId).stream().map(InventoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> listLowStock() {
        return inventoryRepository.findLowStock().stream().map(InventoryResponse::from).toList();
    }

    /**
     * The single call an order placement makes. The guarded conditional UPDATE does the real
     * work; if it affects zero rows we run one extra read here purely to tell the caller *why*
     * (not found / inactive product / insufficient stock) — that diagnosis is off the hot path,
     * so the cost only applies to the failure case.
     */
    @Transactional
    public InventoryResponse decreaseStock(UUID offerId, int quantity) {
        int affected = inventoryRepository.decreaseStock(offerId, quantity);
        if (affected == 0) {
            Inventory inventory = getEntryOrThrow(offerId);
            if (!inventory.getProduct().isActive()) {
                throw new InactiveProductException(inventory.getProduct().getId());
            }
            throw new InsufficientStockException(offerId, inventory.getQuantity(), quantity);
        }
        return InventoryResponse.from(getEntryOrThrow(offerId));
    }

    @Transactional
    public InventoryResponse increaseStock(UUID offerId, int quantity) {
        int affected = inventoryRepository.increaseStock(offerId, quantity);
        if (affected == 0) {
            throw new InventoryNotFoundException(offerId);
        }
        return InventoryResponse.from(getEntryOrThrow(offerId));
    }

    private Inventory getEntryOrThrow(UUID offerId) {
        return inventoryRepository.findByOfferId(offerId)
                .orElseThrow(() -> new InventoryNotFoundException(offerId));
    }
}
