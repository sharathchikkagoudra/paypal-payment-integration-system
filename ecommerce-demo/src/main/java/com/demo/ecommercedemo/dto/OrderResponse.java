package com.demo.ecommercedemo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderResponse {
	
	private String merchantTransactionReference;
    private String orderStatus;
    private String txnReference;
    private String txnStatus;
    private String providerReference;
    private String redirectUrl;
}
