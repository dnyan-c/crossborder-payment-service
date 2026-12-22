package com.fintech.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StripePaymentResponse {

    private String id;

    @JsonProperty("client_secret")
    private String clientSecret;

    private String status;

    public String getId() {
        return id;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getStatus() {
        return status;
    }
}
