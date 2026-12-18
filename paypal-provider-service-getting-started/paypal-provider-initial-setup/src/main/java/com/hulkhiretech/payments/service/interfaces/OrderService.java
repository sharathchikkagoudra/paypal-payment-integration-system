package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.pojo.CaptureOrderResponse;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.CreateOrderResponse;

public interface OrderService {
	
	public CreateOrderResponse createOrder(CreateOrderReq createOrderReq);
	
	public CaptureOrderResponse captureOrder(String providerRefrence);

}
