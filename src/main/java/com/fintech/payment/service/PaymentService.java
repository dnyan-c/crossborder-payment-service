package com.fintech.payment.service;


import java.time.Instant;
import org.springframework.transaction.annotation.Transactional;
import com.fintech.payment.entity.StripeWebhookEventEntity;
import com.fintech.payment.dto.StripeWebhookEvent;
import com.fintech.payment.enums.PaymentStatus;
import com.fintech.payment.exception.PaymentNotFoundException;
import com.fintech.payment.dto.PaymentQuoteResponse;
import com.fintech.payment.dto.PaymentRequest;
import com.fintech.payment.dto.PaymentResponse;
import com.fintech.payment.dto.StripePaymentResponse;
import com.fintech.payment.entity.Payment;
import com.fintech.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import com.fintech.payment.repository.StripeWebhookEventRepository;
import java.math.BigDecimal;
import com.fintech.payment.dto.PaymentEvent;
import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ExchangeRateService exchangeRateService;
    private final CurrencyConversionService conversionService;
    private final StripePaymentService stripePaymentService;
    private final StripeWebhookEventRepository stripeWebhookEventRepository;
    private final PaymentEventProducer paymentEventProducer;



    public PaymentService(
            PaymentRepository paymentRepository,
            ExchangeRateService exchangeRateService,
            CurrencyConversionService conversionService,
            StripePaymentService stripePaymentService,
            StripeWebhookEventRepository stripeWebhookEventRepository,
            PaymentEventProducer paymentEventProducer
            ) {

        this.paymentRepository = paymentRepository;
        this.exchangeRateService = exchangeRateService;
        this.conversionService = conversionService;
        this.stripePaymentService = stripePaymentService;
        this.stripeWebhookEventRepository = stripeWebhookEventRepository;
        this.paymentEventProducer = paymentEventProducer;
    }


    @Transactional
    public PaymentResponse createPayment(PaymentRequest paymentRequest) {

        String sourceCurrency = paymentRequest.getCurrency().toUpperCase();
        BigDecimal exchangeRate = exchangeRateService.getExchangeRateToCad(sourceCurrency);
        BigDecimal targetAmount = conversionService.convertToCAD(paymentRequest.getAmount(), exchangeRate);


        Payment payment = new Payment();
        payment.setCustomerId(paymentRequest.getCustomerId());
        payment.setSourceAmount(paymentRequest.getAmount());
        payment.setSourceCurrency(sourceCurrency);
        payment.setExchangeRate(exchangeRate);
        payment.setTargetAmount(targetAmount);

        StripePaymentResponse stripeResponse =
                stripePaymentService.createPaymentIntent(targetAmount);
        payment.setStripePaymentId(stripeResponse.getId());

        payment.setTargetCurrency("CAD");
        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        System.out.println("Stripe ID: " + stripeResponse.getId());
        System.out.println("Client Secret: " + stripeResponse.getClientSecret());

        return new PaymentResponse(
                savedPayment.getId(),
                savedPayment.getCustomerId(),
                savedPayment.getSourceAmount(),
                savedPayment.getSourceCurrency(),
                savedPayment.getExchangeRate(),
                savedPayment.getTargetAmount(),
                savedPayment.getTargetCurrency(),
                savedPayment.getStatus(),
                savedPayment.getStripePaymentId(),
                stripeResponse.getClientSecret()
        );


    }


    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Payment not found with ID : " + paymentId));

        return new PaymentResponse(
                payment.getId(),
                payment.getCustomerId(),
                payment.getSourceAmount(),
                payment.getSourceCurrency(),
                payment.getExchangeRate(),
                payment.getTargetAmount(),
                payment.getTargetCurrency(),
                payment.getStatus(),
                payment.getStripePaymentId()
        );
    }

    public PaymentQuoteResponse getPaymentQuote(PaymentRequest request) {
        String sourceCurrency = request.getCurrency().toUpperCase();
        BigDecimal exchangeRate = exchangeRateService.getExchangeRateToCad(sourceCurrency);
        BigDecimal cadAmount = conversionService.convertToCAD(request.getAmount(), exchangeRate);

        return new PaymentQuoteResponse(
                request.getAmount(),
                sourceCurrency,
                exchangeRate,
                cadAmount,
                "CAD"
        );
    }


    @Transactional
    public void handleStripeEvent(StripeWebhookEvent event) {

        String eventId = event.id();
        String eventType = event.type();

        // Process only supported events
        if (!eventType.equals("payment_intent.succeeded")
                && !eventType.equals("payment_intent.payment_failed")) {
            return;
        }

        // Atomically register the event
        System.out.println("Processing event: " + eventId);

        int inserted = stripeWebhookEventRepository.insertIfAbsent(
                eventId, eventType, Instant.now()
        );

        System.out.println("Webhook event inserted: " + inserted);

        if (inserted == 0) {
            System.out.println("Duplicate event ignored: " + eventId);
            return;
        }

        String stripePaymentId = event.data().object().id();

        Payment payment = paymentRepository
                .findByStripePaymentId(stripePaymentId)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Payment not found for Stripe ID: " + stripePaymentId
                ));

        // Only PENDING payments can transition to a terminal status
        PaymentStatus newStatus;

        if (eventType.equals("payment_intent.succeeded")) {
            newStatus = PaymentStatus.SUCCEEDED;
        } else {
            newStatus = PaymentStatus.FAILED;
        }

        int updated = paymentRepository.updateStatusIfCurrent(
                stripePaymentId,
                PaymentStatus.PENDING,
                newStatus
        );

        if (updated == 1) {

            System.out.println("Payment status updated to: " + newStatus);

            PaymentEvent paymentEvent = new PaymentEvent(
                    payment.getId(),
                    payment.getStripePaymentId(),
                    payment.getCustomerId(),
                    payment.getSourceAmount(),
                    payment.getSourceCurrency(),
                    newStatus.name(),
                    Instant.now()
            );

            paymentEventProducer.publishPaymentEvent(paymentEvent);

        } else {
            System.out.println(
                    "Payment status was not updated. It may already be completed."
            );
        }

        System.out.println("Payment status updated to: " + payment.getStatus());
    }





}

