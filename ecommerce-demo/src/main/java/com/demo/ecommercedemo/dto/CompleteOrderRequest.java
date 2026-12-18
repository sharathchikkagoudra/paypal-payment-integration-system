package com.demo.ecommercedemo.dto;

import lombok.Data;

@Data
public class CompleteOrderRequest {
	private String txnReference;
    private String merchantTransactionReference;
}
