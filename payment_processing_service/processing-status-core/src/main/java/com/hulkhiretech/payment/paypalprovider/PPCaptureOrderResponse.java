package com.hulkhiretech.payment.paypalprovider;

import lombok.Data;

@Data
public class PPCaptureOrderResponse {
	
	private String orderId;
	
	private String paypalStatus;

}
