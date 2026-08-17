package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.ChargeRequest;
import com.ecommerce.payment.domain.IllegalPaymentStateException;
import com.ecommerce.payment.domain.PaymentDeclinedException;
import com.ecommerce.payment.domain.PaymentNotFoundException;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.gateway.GatewayResult;
import com.ecommerce.payment.gateway.PaymentGateway;
import com.ecommerce.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    public PaymentService(PaymentRepository paymentRepository, PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public Payment charge(ChargeRequest request) {
        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            Payment payment = existing.get();
            log.info("Idempotency key {} already resolved to a {} payment; not charging again",
                    request.idempotencyKey(), payment.getStatus());

            if (payment.getStatus() == PaymentStatus.FAILED) {
                throw new PaymentDeclinedException(payment.getFailureReason());
            }
            return payment;
        }

        Payment payment = new Payment();
        payment.setIdempotencyKey(request.idempotencyKey());
        payment.setCustomerId(request.customerId());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());

        GatewayResult result = paymentGateway.charge(
                request.idempotencyKey(), request.amount(), request.currency());

        if (result.approved()) {
            payment.setStatus(PaymentStatus.CAPTURED);
            payment.setGatewayReference(result.reference());
            payment.setChargedAt(Instant.now());
            paymentRepository.save(payment);
            return payment;
        }

        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(result.reason());
        paymentRepository.save(payment);

        throw new PaymentDeclinedException(result.reason());
    }

    @Transactional
    public Payment refund(UUID paymentId, String reason) {
        Payment payment = getEntryOrThrow(paymentId);

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            log.info("Payment {} is already refunded; ignoring duplicate command", paymentId);
            return payment;
        }
        if (payment.getStatus() != PaymentStatus.CAPTURED) {
            throw new IllegalPaymentStateException(paymentId, payment.getStatus(), "refund");
        }

        GatewayResult result = paymentGateway.refund(
                payment.getGatewayReference(), payment.getAmount(), payment.getCurrency());

        if (!result.approved()) {

            throw new IllegalStateException(
                    "Gateway refused the refund for payment %s: %s".formatted(paymentId, result.reason()));
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundedAt(Instant.now());
        log.info("Refunded payment {}: {}", paymentId, reason);

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(UUID id) {
        return PaymentResponse.from(getEntryOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByIdempotencyKey(String idempotencyKey) {
        Payment payment = paymentRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "No payment found for idempotency key: " + idempotencyKey));
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listForCustomer(UUID customerId) {
        return paymentRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(PaymentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listByStatus(PaymentStatus status) {
        List<Payment> payments = status != null
                ? paymentRepository.findByStatus(status)
                : paymentRepository.findAll();
        return payments.stream().map(PaymentResponse::from).toList();
    }

    private Payment getEntryOrThrow(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("No payment found for id: " + id));
    }
}
