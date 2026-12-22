package com.fintech.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StripeWebhookEvent(
        String id,
        String type,
        EventData data
) {
    public record EventData(
            PaymentIntent object
    ) {}

    public record PaymentIntent(
            String id,
            String status
    ) {}
}