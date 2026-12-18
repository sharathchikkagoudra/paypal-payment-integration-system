package com.demo.ecommercedemo.dto;

import lombok.Data;

@Data
public class CheckoutRequest {
	private String userId;
    private String productId;
}
