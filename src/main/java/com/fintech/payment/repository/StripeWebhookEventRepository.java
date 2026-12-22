
package com.fintech.payment.repository;

import com.fintech.payment.entity.StripeWebhookEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface StripeWebhookEventRepository
        extends JpaRepository<StripeWebhookEventEntity, String> {

    @Modifying
    @Query(value = """
            INSERT INTO stripe_webhook_events
                (event_id, event_type, processed_at)
            VALUES
                (:eventId, :eventType, :processedAt)
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("eventId") String eventId,
            @Param("eventType") String eventType,
            @Param("processedAt") Instant processedAt
    );
}
