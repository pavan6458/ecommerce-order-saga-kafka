package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.InactiveProductException;
import com.ecommerce.inventory.domain.InsufficientStockException;
import com.ecommerce.inventory.domain.CatalogueEntry;
import com.ecommerce.inventory.domain.CatalogueListing;
import com.ecommerce.inventory.domain.InventoryNotFoundException;
import com.ecommerce.inventory.domain.StockRelease;
import com.ecommerce.inventory.dto.CreateInventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.entity.Product;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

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

    @Transactional(readOnly = true)
    public List<InventoryResponse> listByProductId(String productId) {
        return inventoryRepository.findByProductId(productId).stream().map(InventoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> listLowStock() {
        return inventoryRepository.findLowStock().stream().map(InventoryResponse::from).toList();
    }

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
    public UUID reserveStockForProduct(String productId, int quantity) {

        List<UUID> candidateOffers = inventoryRepository.findByProductId(productId).stream()
                .filter(entry -> entry.getProduct().isActive())
                .filter(entry -> entry.getQuantity() >= quantity)
                .sorted(Comparator.comparingInt(Inventory::getQuantity).reversed())
                .map(Inventory::getOfferId)
                .toList();

        for (UUID offerId : candidateOffers) {
            if (inventoryRepository.decreaseStock(offerId, quantity) == 1) {
                return offerId;
            }
        }
        throw new InsufficientStockException(productId, quantity);
    }

    @Transactional
    public InventoryResponse increaseStock(UUID offerId, int quantity) {
        int affected = inventoryRepository.increaseStock(offerId, quantity);
        if (affected == 0) {
            throw new InventoryNotFoundException(offerId);
        }
        return InventoryResponse.from(getEntryOrThrow(offerId));
    }

    @Transactional
    public int releaseStock(List<StockRelease> releases) {
        for (StockRelease release : releases) {
            int affected = inventoryRepository.increaseStock(release.offerId(), release.quantity());
            if (affected == 0) {
                throw new InventoryNotFoundException(release.offerId());
            }
        }
        return releases.size();
    }

    @Transactional
    public List<CatalogueEntry> onboardListings(List<CatalogueListing> listings) {
        List<CatalogueEntry> entries = new ArrayList<>(listings.size());

        for (CatalogueListing listing : listings) {
            Product product = productService.findOrCreateBySku(
                    listing.sku(), listing.name(), listing.description(), listing.price());

            if (inventoryRepository.existsByOfferId(listing.offerId())) {
                log.info("Offer {} is already stocked; not adding {} more of {}",
                        listing.offerId(), listing.quantity(), listing.sku());
            } else {
                Inventory inventory = new Inventory();
                inventory.setProduct(product);
                inventory.setOfferId(listing.offerId());
                inventory.setQuantity(listing.quantity());
                inventory.setMinStockQuantity(listing.minStockQuantity());
                inventoryRepository.save(inventory);
            }

            entries.add(new CatalogueEntry(
                    product.getId(), product.getSku(), product.getName(),
                    product.getPrice(), product.isActive()));
        }

        return entries;
    }

    private Inventory getEntryOrThrow(UUID offerId) {
        return inventoryRepository.findByOfferId(offerId)
                .orElseThrow(() -> new InventoryNotFoundException(offerId));
    }
}
