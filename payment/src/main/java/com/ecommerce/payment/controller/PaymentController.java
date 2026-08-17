package com.ecommerce.payment.controller;

import com.ecommerce.payment.domain.ChargeRequest;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.service.PaymentService;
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
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> charge(@Valid @RequestBody CreatePaymentRequest request) {
        Payment payment = paymentService.charge(new ChargeRequest(
                request.idempotencyKey(),
                request.customerId(),
                request.amount(),
                request.currency().toUpperCase()));

        PaymentResponse response = PaymentResponse.from(payment);
        return ResponseEntity.created(URI.create("/api/v1/payments/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping("/by-key/{idempotencyKey}")
    public ResponseEntity<PaymentResponse> getPaymentByKey(@PathVariable String idempotencyKey) {
        return ResponseEntity.ok(paymentService.getByIdempotencyKey(idempotencyKey));
    }

    @GetMapping("/by-customer/{customerId}")
    public ResponseEntity<List<PaymentResponse>> listForCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(paymentService.listForCustomer(customerId));
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> listPayments(
            @RequestParam(required = false) PaymentStatus status) {
        return ResponseEntity.ok(paymentService.listByStatus(status));
    }
}
