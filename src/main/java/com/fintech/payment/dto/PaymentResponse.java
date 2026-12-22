
package com.fintech.payment.dto;

import com.fintech.payment.enums.PaymentStatus;

import java.math.BigDecimal;

public class PaymentResponse {

    private Long paymentId;
    private String customerId;
    private BigDecimal sourceAmount;
    private String sourceCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal targetAmount;
    private String targetCurrency;
    private PaymentStatus status;
    private String stripePaymentId;
    private String clientSecret;


    public PaymentResponse(Long paymentId, String customerId,
                           BigDecimal sourceAmount, String sourceCurrency,
                           BigDecimal exchangeRate, BigDecimal targetAmount,
                           String targetCurrency, PaymentStatus status,
                           String stripePaymentId, String clientSecret) {

        this.paymentId = paymentId;
        this.customerId = customerId;
        this.sourceAmount = sourceAmount;
        this.sourceCurrency = sourceCurrency;
        this.exchangeRate = exchangeRate;
        this.targetAmount = targetAmount;
        this.targetCurrency = targetCurrency;
        this.status = status;
        this.stripePaymentId = stripePaymentId;
        this.clientSecret = clientSecret;
    }

    public PaymentResponse(Long paymentId, String customerId,
                           BigDecimal sourceAmount, String sourceCurrency,
                           BigDecimal exchangeRate, BigDecimal targetAmount,
                           String targetCurrency, PaymentStatus status,
                           String stripePaymentId) {
        this.paymentId = paymentId;
        this.customerId = customerId;
        this.sourceAmount = sourceAmount;
        this.sourceCurrency = sourceCurrency;
        this.exchangeRate = exchangeRate;
        this.targetAmount = targetAmount;
        this.targetCurrency = targetCurrency;
        this.status = status;
        this.stripePaymentId = stripePaymentId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getCustomerId() {
        return customerId;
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

    public PaymentStatus getStatus() {
        return status;
    }

    public String getStripePaymentId() {
        return stripePaymentId;
    }

    public String getClientSecret() {
        return clientSecret;
    }
}
