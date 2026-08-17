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

    List<Inventory> findByProductId(String productId);

    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.minStockQuantity")
    List<Inventory> findLowStock();

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Inventory i SET i.quantity = i.quantity - :quantity, i.version = i.version + 1 " +
            "WHERE i.offerId = :offerId AND i.quantity >= :quantity " +
            "AND EXISTS (SELECT 1 FROM Product p WHERE p.id = i.product.id AND p.active = true)")
    int decreaseStock(@Param("offerId") UUID offerId, @Param("quantity") int quantity);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Inventory i SET i.quantity = i.quantity + :quantity, i.version = i.version + 1 " +
            "WHERE i.offerId = :offerId")
    int increaseStock(@Param("offerId") UUID offerId, @Param("quantity") int quantity);
}
