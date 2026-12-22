package com.fintech.payment.service;

import com.fintech.payment.dto.StripePaymentResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class StripePaymentService {

    public final RestClient stripeRestClient;

    public StripePaymentService(RestClient stripeRestClient) {
        this.stripeRestClient = stripeRestClient;
    }

    public StripePaymentResponse createPaymentIntent(BigDecimal cadAmount)
    {
        long amountInCents =  cadAmount.multiply(BigDecimal.valueOf(100))
        .longValueExact();

        MultiValueMap<String, String> request = new LinkedMultiValueMap<>();
        request.add("amount" , String.valueOf(amountInCents));
        request.add("currency" , "CAD");
        request.add("description" , "This is the description");
        request.add("automatic_payment_methods[enabled]", "true");

        return stripeRestClient.post()
                .uri("/v1/payment_intents")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(request)
                .retrieve()
                .body(StripePaymentResponse.class);

    }

}
