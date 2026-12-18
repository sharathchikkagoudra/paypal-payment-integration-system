package com.hulkhiretech.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payment.pojo.CreateTxnReq;
import com.hulkhiretech.payment.pojo.InitiateTxnReq;
import com.hulkhiretech.payment.pojo.PaymentResponse;
import com.hulkhiretech.payment.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/payments")
@Slf4j
public class PaymentController {
	
	private final PaymentService paymentService;
	
	@PostMapping
	public ResponseEntity<PaymentResponse> createPayment(@RequestBody CreateTxnReq request) {
		log.info("createPayment Called with request: {}", request);
		
		PaymentResponse response = paymentService.createPayment(request);
		
		log.info("Received response from PaymentService: {}", response);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	@PostMapping("/{txnReference}/initiate")
	public ResponseEntity<PaymentResponse> initiatePayment(@PathVariable String txnReference, 
			@RequestBody InitiateTxnReq request) {
		log.info("InitiatePayment Called for ID: {}", txnReference);
		
		PaymentResponse response = paymentService.initiatePayment(txnReference, request);
		log.info("Received response from PaymentService: {}", response);
		
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	@PostMapping("/{txnReference}/capture")
	public ResponseEntity<PaymentResponse> capturePayment(@PathVariable String txnReference) {
		log.info("CapturePayment Called for ID: {}", txnReference);
		
		PaymentResponse response = paymentService.capturePayment(txnReference);
		log.info("Received response from PaymentService: {}", response);
		
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
}
