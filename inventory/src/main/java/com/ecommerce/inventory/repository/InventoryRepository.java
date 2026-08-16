package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    Optional<Inventory> findByOfferId(UUID offerId);

    boolean existsByOfferId(UUID offerId);

    /** Every seller's stock for one product. */
    List<Inventory> findByProductId(String productId);

    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.minStockQuantity")
    List<Inventory> findLowStock();

    /**
     * The real concurrency guard: a single conditional UPDATE, not a read-then-write. Postgres
     * takes a row-level write lock during the UPDATE, so concurrent decrements on the same offer
     * serialize automatically — the second one re-evaluates the WHERE clause against the
     * already-decremented row. The EXISTS subquery keeps the "inactive products can't be
     * decremented" rule inside the same atomic statement. Returns the affected-row count:
     * 1 = success, 0 = the offer doesn't exist, its product is inactive, or there isn't enough
     * stock (caller must inspect further to tell which).
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Inventory i SET i.quantity = i.quantity - :quantity, i.version = i.version + 1 " +
            "WHERE i.offerId = :offerId AND i.quantity >= :quantity " +
            "AND EXISTS (SELECT 1 FROM Product p WHERE p.id = i.product.id AND p.active = true)")
    int decreaseStock(@Param("offerId") UUID offerId, @Param("quantity") int quantity);

    /** Unconditional restock — no quantity guard needed since adding stock can't drive it negative. */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Inventory i SET i.quantity = i.quantity + :quantity, i.version = i.version + 1 " +
            "WHERE i.offerId = :offerId")
    int increaseStock(@Param("offerId") UUID offerId, @Param("quantity") int quantity);
}
