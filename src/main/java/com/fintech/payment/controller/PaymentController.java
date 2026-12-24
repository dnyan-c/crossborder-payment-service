
package com.fintech.payment.controller;

import com.fintech.payment.dto.PaymentQuoteResponse;
import com.fintech.payment.dto.PaymentRequest;
import com.fintech.payment.dto.PaymentResponse;
import com.fintech.payment.service.PaymentService;
import com.fintech.payment.service.StripeWebhookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "https://crossborder-payment-service.vercel.app"
})
public class PaymentController {

    private final PaymentService paymentService;
    private final StripeWebhookService stripeWebhookService;


    public PaymentController(
            PaymentService paymentService,
            StripeWebhookService stripeWebhookService) {
        this.paymentService = paymentService;
        this.stripeWebhookService = stripeWebhookService;
    }

    @PostMapping("/payment")
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/payment/id/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId) {

        PaymentResponse response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/payment/quote")
    public ResponseEntity<PaymentQuoteResponse> getPaymentQuote(
            @Valid @RequestBody PaymentRequest request) {

        PaymentQuoteResponse response = paymentService.getPaymentQuote(request);
        return ResponseEntity.ok(response);
    }



    @PostMapping("/payment/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) {

        System.out.println("========== STRIPE WEBHOOK RECEIVED ==========");
        System.out.println("Payload received: " + (payload != null));
        System.out.println("Payload length: " +
                (payload == null ? 0 : payload.length()));

        try {
            // Verify Stripe signature and process the event
            stripeWebhookService.processWebhook(payload, signature);

            System.out.println("Webhook processed successfully");
            System.out.println("=============================================");

            return ResponseEntity.ok("Webhook processed successfully");

        } catch (IllegalArgumentException ex) {

            System.err.println("Webhook validation error: " + ex.getMessage());

            return ResponseEntity.badRequest()
                    .body("Invalid webhook: " + ex.getMessage());

        } catch (Exception ex) {

            System.err.println("Webhook processing failed");
            ex.printStackTrace();

            return ResponseEntity.internalServerError()
                    .body("Webhook processing failed");
        }
    }


}
