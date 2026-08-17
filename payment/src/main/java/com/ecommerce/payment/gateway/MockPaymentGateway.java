package com.ecommerce.payment.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Slf4j
public class MockPaymentGateway implements PaymentGateway {

    private final BigDecimal declineAbove;

    public MockPaymentGateway(@Value("${payment.gateway.decline-above}") BigDecimal declineAbove) {
        this.declineAbove = declineAbove;
    }

    @Override
    public GatewayResult charge(String orderNumber, BigDecimal amount, String currency) {
        if (amount.compareTo(declineAbove) > 0) {
            log.info("Mock gateway declining {} {} for order {} (limit {})",
                    amount, currency, orderNumber, declineAbove);
            return GatewayResult.declined(
                    "Amount %s %s exceeds the authorised limit of %s".formatted(amount, currency, declineAbove));
        }

        String reference = "MOCK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        log.info("Mock gateway approving {} {} for order {} as {}", amount, currency, orderNumber, reference);
        return GatewayResult.approved(reference);
    }

    @Override
    public GatewayResult refund(String gatewayReference, BigDecimal amount, String currency) {

        String reference = "MOCK-RFND-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        log.info("Mock gateway refunding {} {} against {} as {}", amount, currency, gatewayReference, reference);
        return GatewayResult.approved(reference);
    }
}
