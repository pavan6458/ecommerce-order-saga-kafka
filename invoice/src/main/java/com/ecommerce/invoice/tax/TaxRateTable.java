package com.ecommerce.invoice.tax;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Component
@ConfigurationProperties(prefix = "invoice.tax")
@Data
public class TaxRateTable {

    private Map<String, BigDecimal> rates = new LinkedHashMap<>();

    public Optional<BigDecimal> rateFor(String countryCode) {
        return Optional.ofNullable(rates.get(countryCode));
    }
}
