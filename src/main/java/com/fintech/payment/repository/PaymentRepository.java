package com.fintech.payment.repository;

import com.fintech.payment.entity.Payment;
import com.fintech.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByStripePaymentId(String stripePaymentId);


    @Modifying
    @Query("""
    UPDATE Payment p
    SET p.status = :newStatus
    WHERE p.stripePaymentId = :stripePaymentId
      AND p.status = :currentStatus
""")
    int updateStatusIfCurrent(
            @Param("stripePaymentId") String stripePaymentId,
            @Param("currentStatus") PaymentStatus currentStatus,
            @Param("newStatus") PaymentStatus newStatus
    );

}
