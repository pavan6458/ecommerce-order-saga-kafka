package com.ecommerce.payment.gateway;

import java.math.BigDecimal;

public interface PaymentGateway {

    GatewayResult charge(String orderNumber, BigDecimal amount, String currency);

    GatewayResult refund(String gatewayReference, BigDecimal amount, String currency);
}
