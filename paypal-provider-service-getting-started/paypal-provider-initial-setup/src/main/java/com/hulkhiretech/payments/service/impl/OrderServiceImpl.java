package com.hulkhiretech.payments.service.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypal.PaypalOrderResponse;
import com.hulkhiretech.payments.pojo.CaptureOrderResponse;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.CreateOrderResponse;
import com.hulkhiretech.payments.service.client.PaypalClient;
import com.hulkhiretech.payments.service.helper.CaptureOrderHelper;
import com.hulkhiretech.payments.service.helper.CreateOrderHelper;
import com.hulkhiretech.payments.service.interfaces.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final PaypalClient paypalClient;

	private final CreateOrderHelper createOrderHelper;
	
	private final CaptureOrderHelper captureOrderHelper;

	@Override
	public CreateOrderResponse createOrder(CreateOrderReq createOrderReq) {
		log.info("createOrder called in OrderServiceImpl");

		HttpRequest httpRequest = createOrderHelper.prepareCreateOrderRequest(createOrderReq);

		ResponseEntity<String> httpResponse = paypalClient.makeCall(httpRequest);
		log.info("Received HTTP response from Paypal: {}", httpResponse);

		PaypalOrderResponse paypalCreateOrderResponse = createOrderHelper.processCreateOrderResponse(httpResponse);
		log.info("Received response from Paypal: {}", paypalCreateOrderResponse);

		CreateOrderResponse createOrderResp = new CreateOrderResponse();
		createOrderResp.setOrderId(paypalCreateOrderResponse.getId());
		createOrderResp.setPaypalStatus(paypalCreateOrderResponse.getStatus());
		createOrderResp.setRedirectUrl(paypalCreateOrderResponse.getLinks().stream()
				.filter(link -> "payer-action".equals(link.getRel()))
				.map(link -> link.getHref())
				.findFirst()
				.orElse(null));

		log.info("Returning CreateOrderResponse from OrderServiceImpl: {}", createOrderResp);
		return createOrderResp;
	}

	@Override
	public CaptureOrderResponse captureOrder(String providerRefrence) {
		log.info("captureOrder called in OrderServiceImpl");
		
		HttpRequest httpRequest = captureOrderHelper.prepareCaptureOrderRequest(providerRefrence);
		log.info("Prepared HTTP request for capturing order: {}", httpRequest);
		
		ResponseEntity<String> httpResponse = paypalClient.makeCall(httpRequest);
		log.info("Received HTTP response from Paypal: {}", httpResponse);
		
		PaypalOrderResponse processCaptureOrderResponse = captureOrderHelper.processCaptureOrderResponse(httpResponse);
		
		CaptureOrderResponse captureOrderResp = new CaptureOrderResponse();
		captureOrderResp.setOrderId(processCaptureOrderResponse.getId());
		captureOrderResp.setPaypalStatus(processCaptureOrderResponse.getStatus());
	
		return captureOrderResp;
	}
}
