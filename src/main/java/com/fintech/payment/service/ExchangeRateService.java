package com.fintech.payment.service;

import com.fintech.payment.enums.SupportCurrency;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class ExchangeRateService {
    private final RestClient restClient;

    public ExchangeRateService(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://api.frankfurter.dev")
                .build();
    }

    public BigDecimal getExchangeRateToCad(String sourceCurrency) {
        String currency = sourceCurrency.toUpperCase(Locale.ROOT);

        try{
            SupportCurrency.valueOf(currency);
        }catch (IllegalArgumentException e){
            throw new IllegalArgumentException("Unsupported currency: " + sourceCurrency);
        }

        if ("CAD".equals(currency)) {
            return BigDecimal.ONE;
        }

        ExchangeRateResponse response = restClient.get()
                .uri("/v2/rate/{from}/CAD", currency)
                .retrieve().body(ExchangeRateResponse.class);

        if (response == null || response.rate() == null) {
            throw new IllegalStateException("Unable to retrieve exchange rate");
        }
        return response.rate();
    }

    private record ExchangeRateResponse(
            LocalDate date,
            String base,
            String quote,
            BigDecimal rate
    ) {

    }
}
