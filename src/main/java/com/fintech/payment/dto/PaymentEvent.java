
package com.fintech.payment.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(
        Long paymentId,
        String stripePaymentId,
        String customerId,
        BigDecimal amount,
        String currency,
        String status,
        Instant eventTime
) {}
