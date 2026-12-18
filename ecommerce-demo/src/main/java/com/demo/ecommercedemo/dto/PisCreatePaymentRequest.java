package com.demo.ecommercedemo.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PisCreatePaymentRequest {
	private String userId;
    private String paymentMethod;                // "APM"
    private String provider;                     // "PAYPAL"
    private String paymentType;                  // "SALE"
    private BigDecimal amount;
    private String currency;
    private String merchantTransactionReference;
}
