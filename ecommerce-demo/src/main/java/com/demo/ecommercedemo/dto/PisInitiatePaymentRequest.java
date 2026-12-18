package com.demo.ecommercedemo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PisInitiatePaymentRequest {
	private String returnUrl;
    private String cancelUrl;
}
