package com.ecommerce.invoice.repository;

import com.ecommerce.invoice.domain.InvoiceStatus;
import com.ecommerce.invoice.entity.Invoice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findByOrderNumber(String orderNumber);

    @EntityGraph(attributePaths = "lines")
    Optional<Invoice> findWithLinesByOrderNumber(String orderNumber);

    @EntityGraph(attributePaths = "lines")
    Optional<Invoice> findWithLinesById(UUID id);

    @EntityGraph(attributePaths = "lines")
    Optional<Invoice> findWithLinesByInvoiceNumber(String invoiceNumber);

    boolean existsByOrderNumber(String orderNumber);

    List<Invoice> findByStatus(InvoiceStatus status);
}
