package com.ecommerce.invoice.controller;

import com.ecommerce.invoice.domain.InvoiceStatus;
import com.ecommerce.invoice.dto.InvoiceResponse;
import com.ecommerce.invoice.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable UUID id) {
        return ResponseEntity.ok(invoiceService.getById(id));
    }

    @GetMapping("/by-order/{orderNumber}")
    public ResponseEntity<InvoiceResponse> getInvoiceByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(invoiceService.getByOrderNumber(orderNumber));
    }

    @GetMapping("/by-number/{invoiceNumber}")
    public ResponseEntity<InvoiceResponse> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        return ResponseEntity.ok(invoiceService.getByInvoiceNumber(invoiceNumber));
    }

    @GetMapping
    public ResponseEntity<List<InvoiceResponse>> listInvoices(
            @RequestParam(required = false) InvoiceStatus status) {
        return ResponseEntity.ok(invoiceService.listByStatus(status));
    }

    @PatchMapping("/by-order/{orderNumber}/void")
    public ResponseEntity<InvoiceResponse> voidInvoice(@PathVariable String orderNumber) {
        return ResponseEntity.ok(invoiceService.voidInvoice(orderNumber));
    }
}
