
package com.fintech.payment.service;

import com.fintech.payment.dto.PaymentEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    @KafkaListener(
            topics = "payment-events",
            groupId = "payment-service-group"
    )
    public void consumePaymentEvent(PaymentEvent event) {

        System.out.println("========== KAFKA EVENT RECEIVED ==========");

        System.out.println("Payment ID: " + event.paymentId());
        System.out.println("Stripe Payment ID: " + event.stripePaymentId());
        System.out.println("Customer ID: " + event.customerId());
        System.out.println("Amount: " + event.amount());
        System.out.println("Currency: " + event.currency());
        System.out.println("Payment Status: " + event.status());
        System.out.println("Event Time: " + event.eventTime());

        System.out.println("==========================================");
    }
}
