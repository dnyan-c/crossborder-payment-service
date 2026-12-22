
package com.fintech.payment.service;

import com.fintech.payment.dto.StripeWebhookEvent;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class StripeWebhookService {

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    public StripeWebhookService(
            ObjectMapper objectMapper,
            PaymentService paymentService) {
        this.objectMapper = objectMapper;
        this.paymentService = paymentService;
    }

    public void processWebhook(String payload, String signature)
            throws JacksonException {

        // Verify the webhook signature using Stripe's SDK

        System.out.println("Verifying Stripe webhook signature...");

        try {
            Webhook.constructEvent(payload, signature, webhookSecret);
            System.out.println("Stripe signature verified successfully");
        } catch (SignatureVerificationException ex) {
            System.out.println("Stripe signature verification failed");
            throw new IllegalArgumentException("Invalid Stripe signature", ex);
        }

        StripeWebhookEvent event =
                objectMapper.readValue(payload, StripeWebhookEvent.class);

        System.out.println("Stripe Event ID: " + event.id());
        System.out.println("Stripe Event Type: " + event.type());

        paymentService.handleStripeEvent(event);

        System.out.println("PaymentService webhook handling completed");

    }
}
