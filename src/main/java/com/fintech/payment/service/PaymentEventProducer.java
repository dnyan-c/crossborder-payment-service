
package com.fintech.payment.service;

import com.fintech.payment.dto.PaymentEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private static final String TOPIC = "payment-events";

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public PaymentEventProducer(
            KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentEvent(PaymentEvent event) {

        String key = String.valueOf(event.paymentId());

        kafkaTemplate.send(TOPIC, key, event)
                .whenComplete((result, exception) -> {

                    if (exception != null) {
                        System.err.println(
                                "Failed to publish payment event: "
                                        + exception.getMessage()
                        );
                    } else {
                        System.out.println(
                                "Payment event published successfully. "
                                        + "Topic: " + result.getRecordMetadata().topic()
                                        + ", Partition: "
                                        + result.getRecordMetadata().partition()
                        );
                    }
                });
    }
}
