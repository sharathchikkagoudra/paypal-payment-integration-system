package com.hulkhiretech.payments.pojo;

import lombok.Data;

@Data
public class CreateOrderResponse {
	
	private String orderId;
	
	private String paypalStatus;
	
	private String redirectUrl;

}
