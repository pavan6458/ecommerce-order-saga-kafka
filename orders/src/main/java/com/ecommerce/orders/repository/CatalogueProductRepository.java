package com.ecommerce.orders.repository;

import com.ecommerce.orders.entity.CatalogueProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CatalogueProductRepository extends JpaRepository<CatalogueProduct, String> {

    Optional<CatalogueProduct> findBySku(String sku);

    List<CatalogueProduct> findByActiveTrue();
}
