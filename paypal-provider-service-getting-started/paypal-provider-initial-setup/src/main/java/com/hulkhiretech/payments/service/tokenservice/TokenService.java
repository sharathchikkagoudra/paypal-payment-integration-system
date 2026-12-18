package com.hulkhiretech.payments.service.tokenservice;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.paypal.PaypalOAuthToken;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenService {
	
	private static String accessToken;
	
	private final HttpServiceEngine httpServiceEngine;
	
	private final ScheduledExecutorService scheduler;
	
	private final ObjectMapper objectMapper;
	
	@Value("${paypal.client.id}")
	String paypalClientId;
	
	@Value("${paypal.client.secret}")
	String paypalClientSecret;
	
	@Value("${paypal.oauth.url}")
	String oAuthUrl;
	
	public String getAccessToken() {
		log.info("getAccessToken called in TokenService");
		
		if(accessToken != null) {
			log.info("Access Token already exists: {}", accessToken);
			return accessToken;
		}
		
		log.info("Access Token does not exist. Generating new access token...");
		
		HttpRequest httpRequest = prepareOAuthRequest();
				
		ResponseEntity<String> response = httpServiceEngine.makeHttpCall(httpRequest);
		log.info("Response from HttpServiceEngine: {}", response.getBody());
		
		//Convert response from JSON to Java object and extract access token and expiry time
		PaypalOAuthToken token = null;
		try {
			token = objectMapper.readValue(response.getBody(), PaypalOAuthToken.class);
			log.info("Parsed response from PayPal OAuth API: {}", token);
		}
		catch (Exception e) {
			throw new RuntimeException("Error parsing response from PayPal OAuth API: " + e.getMessage());
		}
		
		//From above expiry time reduce 15 minutes
		long reducedExpiryTime = token.getExpiresIn() - (15 * 60);
		
		//set expiry time
		accessToken = token.getAccessToken();
		
		scheduler.schedule(() -> {
			log.info("Access Token expired. Clearing access token...");
			accessToken = null;
		}, reducedExpiryTime, TimeUnit.SECONDS);
		
		log.info("Access Token generated: {}", accessToken);
		return accessToken;
	}

	private HttpRequest prepareOAuthRequest() {
		//TODO: Define to call OAuth API of paypal
		//TODO: Implement the logic to make an HTTP call to OAuth API of PayPal and retrieve the access token
		HttpHeaders customHttpHeaders = new HttpHeaders();
		customHttpHeaders.setBasicAuth(paypalClientId, paypalClientSecret);
		customHttpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
		
		HttpRequest httpRequest = HttpRequest.builder()
				  .httpMethod(HttpMethod.POST)
				  .url(oAuthUrl)
				  .httpHeaders(customHttpHeaders)
				  .body(Constant.GRANT_TYPE_CLIENT_CREDENTIALS)
				  .build();
		return httpRequest;
	}
}
