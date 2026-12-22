package com.fintech.payment;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;


@Configuration
public class StripeConfig {

    @Value("${stripe.secret-key}")
    private String secretKey;


    @Bean
    public RestClient  stripeRestClient() {
       return RestClient.builder()
               .baseUrl("https://api.stripe.com")
               .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer "+secretKey)
               .build();
    }
}
