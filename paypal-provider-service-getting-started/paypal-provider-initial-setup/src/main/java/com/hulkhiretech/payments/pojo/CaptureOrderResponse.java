package com.hulkhiretech.payments.pojo;

import lombok.Data;

@Data
public class CaptureOrderResponse {
	
	private String orderId;
	
	private String paypalStatus;

}
