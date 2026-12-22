package com.fintech.payment;

//import com.fintech.payment.service.ExchangeRateService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CrossborderPaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrossborderPaymentApplication.class, args);
    }


//	@Bean
//    CommandLineRunner testExchangeRate(ExchangeRateService service) {
//		return args -> {
//			System.out.println("USD to CAD: "
//					+ service.getExchangeRateToCad("USD"));
//
//			System.out.println("INR to CAD: "
//					+ service.getExchangeRateToCad("INR"));
//		};
//	}

}
