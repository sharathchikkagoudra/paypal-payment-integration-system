package com.hulkhiretech.payment.service.helper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ProcessingException;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.paypalprovider.PPCaptureOrderResponse;
import com.hulkhiretech.payment.paypalprovider.PPErrorResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaypalProviderCaptureOrderHelper {
	
	private static final String COMPLETED = "COMPLETED";

	private final ObjectMapper objectMapper;

	@Value("${paypal.provider.captureOrder.url}")
	private String paypalProviderCaptureOrderUrl;
	
	public HttpRequest prepareCaptureOrderRequest(String providerReference) {
		HttpHeaders customHttpHeaders = new HttpHeaders();
		//customHttpHeaders.setContentType(MediaType.APPLICATION_JSON);
		
		String url = paypalProviderCaptureOrderUrl.replace("{orderId}", providerReference);
		
		HttpRequest httpRequest = HttpRequest.builder()
				.httpMethod(HttpMethod.POST)
				.url(url)
				.httpHeaders(customHttpHeaders)
				.body("")
				.build();
		return httpRequest;
	}
	
	public PPCaptureOrderResponse processCaptureOrderResponse(ResponseEntity<String> httpResponse) {

		if(httpResponse.getStatusCode().is2xxSuccessful()) {

			PPCaptureOrderResponse paypalCaptureOrderResponse = parseCaptureOrderJsonResponse(httpResponse);

			if(paypalCaptureOrderResponse != null 
					&& paypalCaptureOrderResponse.getOrderId() != null 
					&& paypalCaptureOrderResponse.getPaypalStatus() != null
					&& paypalCaptureOrderResponse.getPaypalStatus().equalsIgnoreCase(COMPLETED)) {
				log.info("Paypal response is success");

				return paypalCaptureOrderResponse;
			}
		}

		//if 4xx or 5xx error
		if(httpResponse.getStatusCode().is4xxClientError() || httpResponse.getStatusCode().is5xxServerError()) {
			log.error("Received error response from Paypal: {}", httpResponse);

			PPErrorResponse paypalProviderError = parsePaypalError(httpResponse);

			if(paypalProviderError != null) {
				log.error("Parsed Paypal error response: {}", paypalProviderError);
				
				throw new ProcessingException(paypalProviderError.getErrorCode(), 
						paypalProviderError.getErrorMessage(), 
						HttpStatus.valueOf(httpResponse.getStatusCode().value()));
			}
		}
		throw new ProcessingException(ErrorCodeEnum.PAYPAL_CAPTURE_ORDER_FAILED.getErrorCode(),
				ErrorCodeEnum.PAYPAL_CAPTURE_ORDER_FAILED.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	private PPCaptureOrderResponse parseCaptureOrderJsonResponse(ResponseEntity<String> httpResponse) {
		PPCaptureOrderResponse paypalCaptureOrderResponse = null;
		try {
			paypalCaptureOrderResponse = objectMapper
					.readValue(httpResponse.getBody(), PPCaptureOrderResponse.class);
		} 
		catch (Exception e) {
			// TODO Auto-generated catch block
			log.error("Error while parsing Paypal response: {}", e.getMessage(), e);
			throw new RuntimeException("Error while parsing Paypal response", e);
		}
		log.info("Parsed Paypal response: {}", paypalCaptureOrderResponse);
		return paypalCaptureOrderResponse;
	}

	private PPErrorResponse parsePaypalError(ResponseEntity<String> httpResponse) {

		PPErrorResponse paypalError = null;

		try {
			paypalError = objectMapper.readValue(httpResponse.getBody(), PPErrorResponse.class);
		} catch (Exception e) {
			log.error("Error while parsing Paypal error response: {}", e.getMessage(), e);
			throw new RuntimeException("Error while parsing Paypal error response", e);
		}
		log.error("Parsed Paypal error response: {}", paypalError);
		return paypalError;
	}
}
