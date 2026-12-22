package com.fintech.payment.dto;

import java.math.BigDecimal;

public class PaymentQuoteResponse {

    private BigDecimal sourceAmount;
    private String sourceCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal targetAmount;
    private String targetCurrency;

    public PaymentQuoteResponse(BigDecimal sourceAmount, String sourceCurrency,
                                BigDecimal exchangeRate, BigDecimal targetAmount,
                                String targetCurrency) {
        this.sourceAmount = sourceAmount;
        this.sourceCurrency = sourceCurrency;
        this.exchangeRate = exchangeRate;
        this.targetAmount = targetAmount;
        this.targetCurrency = targetCurrency;
    }

    public BigDecimal getSourceAmount() {
        return sourceAmount;
    }

    public String getSourceCurrency() {
        return sourceCurrency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public String getTargetCurrency() {
        return targetCurrency;
    }
}