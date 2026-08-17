package com.ecommerce.invoice.service;

import com.ecommerce.invoice.domain.InvoiceGenerationRequest;
import com.ecommerce.invoice.domain.InvoiceNotFoundException;
import com.ecommerce.invoice.domain.InvoiceStatus;
import com.ecommerce.invoice.domain.TaxJurisdictionUnknownException;
import com.ecommerce.invoice.dto.InvoiceResponse;
import com.ecommerce.invoice.entity.Invoice;
import com.ecommerce.invoice.entity.InvoiceLine;
import com.ecommerce.invoice.repository.InvoiceRepository;
import com.ecommerce.invoice.tax.TaxRateTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class InvoiceService {

    private static final int AMOUNT_SCALE = 2;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final DateTimeFormatter INVOICE_NUMBER_DATE =
            DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

    private final InvoiceRepository invoiceRepository;
    private final TaxRateTable taxRateTable;

    public InvoiceService(InvoiceRepository invoiceRepository, TaxRateTable taxRateTable) {
        this.invoiceRepository = invoiceRepository;
        this.taxRateTable = taxRateTable;
    }

    @Transactional
    public Invoice generate(InvoiceGenerationRequest request) {
        Optional<Invoice> existing = invoiceRepository.findWithLinesByOrderNumber(request.orderNumber());
        if (existing.isPresent()) {
            log.info("Order {} already has invoice {}; not issuing another",
                    request.orderNumber(), existing.get().getInvoiceNumber());
            return existing.get();
        }

        BigDecimal taxRatePercent = taxRateTable.rateFor(request.billingCountryCode())
                .orElseThrow(() -> new TaxJurisdictionUnknownException(request.billingCountryCode()));

        BigDecimal subtotal = request.lines().stream()
                .map(InvoiceGenerationRequest.Line::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);

        BigDecimal taxAmount = subtotal.multiply(taxRatePercent)
                .divide(HUNDRED, AMOUNT_SCALE, RoundingMode.HALF_UP);

        Invoice invoice = new Invoice();
        invoice.setSagaId(request.sagaId());
        invoice.setOrderId(request.orderId());
        invoice.setOrderNumber(request.orderNumber());
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setCustomerId(request.customerId());
        invoice.setBillingCountryCode(request.billingCountryCode());
        invoice.setSubtotal(subtotal);
        invoice.setTaxRatePercent(taxRatePercent);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(subtotal.add(taxAmount));
        invoice.setCurrency(request.currency());
        invoice.setStatus(InvoiceStatus.GENERATED);

        for (InvoiceGenerationRequest.Line line : request.lines()) {
            invoice.getLines().add(toInvoiceLine(line, invoice));
        }

        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getByOrderNumber(String orderNumber) {
        Invoice invoice = invoiceRepository.findWithLinesByOrderNumber(orderNumber)
                .orElseThrow(() -> new InvoiceNotFoundException("No invoice found for order: " + orderNumber));
        return InvoiceResponse.from(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getById(UUID id) {
        Invoice invoice = invoiceRepository.findWithLinesById(id)
                .orElseThrow(() -> new InvoiceNotFoundException("No invoice found for id: " + id));
        return InvoiceResponse.from(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getByInvoiceNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findWithLinesByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new InvoiceNotFoundException("No invoice found: " + invoiceNumber));
        return InvoiceResponse.from(invoice);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> listByStatus(InvoiceStatus status) {
        List<Invoice> invoices = status != null
                ? invoiceRepository.findByStatus(status)
                : invoiceRepository.findAll();
        return invoices.stream().map(InvoiceResponse::from).toList();
    }

    @Transactional
    public InvoiceResponse voidInvoice(String orderNumber) {
        Invoice invoice = invoiceRepository.findWithLinesByOrderNumber(orderNumber)
                .orElseThrow(() -> new InvoiceNotFoundException("No invoice found for order: " + orderNumber));

        if (invoice.getStatus() == InvoiceStatus.VOIDED) {
            return InvoiceResponse.from(invoice);
        }

        invoice.setStatus(InvoiceStatus.VOIDED);
        invoice.setVoidedAt(Instant.now());
        log.info("Voided invoice {} for order {}", invoice.getInvoiceNumber(), orderNumber);

        return InvoiceResponse.from(invoiceRepository.save(invoice));
    }

    private InvoiceLine toInvoiceLine(InvoiceGenerationRequest.Line line, Invoice invoice) {
        InvoiceLine invoiceLine = new InvoiceLine();
        invoiceLine.setInvoice(invoice);
        invoiceLine.setProductId(line.productId());
        invoiceLine.setDescription(line.description());
        invoiceLine.setQuantity(line.quantity());
        invoiceLine.setUnitPrice(line.unitPrice());
        invoiceLine.setLineTotal(line.lineTotal());
        return invoiceLine;
    }

    private String generateInvoiceNumber() {
        String datePart = INVOICE_NUMBER_DATE.format(Instant.now());
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "INV-" + datePart + "-" + suffix;
    }
}
