package com.hulkhiretech.payment.paypalprovider;

import lombok.Data;

@Data
public class PPCreateOrderResponse {
	
	private String orderId;
	
	private String paypalStatus;
	
	private String redirectUrl;

}
