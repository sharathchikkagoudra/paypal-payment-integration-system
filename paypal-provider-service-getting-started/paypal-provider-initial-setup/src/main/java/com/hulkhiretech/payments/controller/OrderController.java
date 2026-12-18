package com.hulkhiretech.payments.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.paypal.PaypalOrderResponse;
import com.hulkhiretech.payments.pojo.CaptureOrderResponse;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.CreateOrderResponse;
import com.hulkhiretech.payments.service.interfaces.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/orders")
@Slf4j
@RequiredArgsConstructor
public class OrderController {
	
	private final OrderService orderService;
	
	@PostMapping
	public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderReq createOrderReq) {
		log.info("createOrder called in OrderController"+ "createOrderReq: {}", createOrderReq);
		
		CreateOrderResponse createOrderResponse = orderService.createOrder(createOrderReq);
		
		log.info("Returning CreateOrderResponse from OrderController: {}", createOrderResponse);
		return ResponseEntity.status(HttpStatus.CREATED).body(createOrderResponse);
	}
	
	@PostMapping("/{providerReference}/capture")
	public ResponseEntity<CaptureOrderResponse> captureOrder(@PathVariable String providerReference) {
		log.info("captureOrder called in OrderController");
		
		CaptureOrderResponse response = orderService.captureOrder(providerReference);
		
		log.info("Returning response from captureOrder in OrderController: {}", response);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
}
