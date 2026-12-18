package com.hulkhiretech.payments.service.client;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.service.tokenservice.TokenService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaypalClient {
	
	private final TokenService tokenService;
	private final HttpServiceEngine httpServiceEngine;
	
	public ResponseEntity<String> makeCall(HttpRequest httpRequest) {
		log.info("makeCall called in PaypalClient with HttpRequest: {}", httpRequest);
		
		//Get access token from TokenService
		String accessToken = tokenService.getAccessToken();
		
		//Add access token to HttpRequest headers
		httpRequest.getHttpHeaders().setBearerAuth(accessToken);
		
		//TODO: Make HTTP call to HttpServiceEngine
		ResponseEntity<String>  httpResponse= httpServiceEngine.makeHttpCall(httpRequest);
		log.info("HTTP Response from HttpServiceEngine: {}", httpResponse);
		
		return httpResponse;
	}
}
