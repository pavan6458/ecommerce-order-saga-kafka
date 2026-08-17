package com.ecommerce.invoice.entity;

import com.ecommerce.invoice.domain.InvoiceStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "invoices",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_invoices_order_number", columnNames = "order_number"),
                @UniqueConstraint(name = "uk_invoices_invoice_number", columnNames = "invoice_number")
        },
        indexes = {
                @Index(name = "idx_invoices_order_id", columnList = "order_id"),
                @Index(name = "idx_invoices_saga_id", columnList = "saga_id"),
                @Index(name = "idx_invoices_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Invoice {

    private static final int AMOUNT_SCALE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "saga_id", nullable = false, updatable = false)
    private UUID sagaId;

    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "order_number", length = 50, nullable = false, updatable = false)
    private String orderNumber;

    @Column(name = "invoice_number", length = 50, nullable = false, updatable = false)
    private String invoiceNumber;

    @Column(name = "customer_id", nullable = false, updatable = false)
    private UUID customerId;

    @Column(name = "billing_country_code", length = 2, nullable = false, updatable = false)
    private String billingCountryCode;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal subtotal;

    @Column(name = "tax_rate_percent", nullable = false, precision = 5, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal taxRatePercent;

    @Column(name = "tax_amount", nullable = false, precision = 12, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal taxAmount;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal totalAmount;

    @Column(name = "currency", length = 3, nullable = false, updatable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = InvoiceStatus.MAX_LENGTH, nullable = false)
    private InvoiceStatus status;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InvoiceLine> lines = new ArrayList<>();

    @Column(name = "voided_at")
    private Instant voidedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
