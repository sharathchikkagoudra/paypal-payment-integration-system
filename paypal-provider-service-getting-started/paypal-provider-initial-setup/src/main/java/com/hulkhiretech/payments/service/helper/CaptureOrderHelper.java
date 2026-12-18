package com.hulkhiretech.payments.service.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypal.PaypalOrderResponse;
import com.hulkhiretech.payments.paypal.PaypalError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CaptureOrderHelper {

	private static final String COMPLETED = "COMPLETED";

	@Value("${paypal.captureOrder.url.template}")
	private String captureOrderUrlTemplate;
	
	private final ObjectMapper objectMapper;

	public HttpRequest prepareCaptureOrderRequest(String orderId) {
		HttpHeaders customHttpHeaders = new HttpHeaders();
		customHttpHeaders.add("PayPal-Request-Id", UUID.randomUUID().toString());
		customHttpHeaders.setContentType(MediaType.APPLICATION_JSON);
		//Note: We will add AccessToken in PaypalClient
		
		String captureOrderUrl = captureOrderUrlTemplate.replace("{orderId}", orderId);

		HttpRequest httpRequest = HttpRequest.builder()
				.httpMethod(HttpMethod.POST)
				.url(captureOrderUrl)
				.httpHeaders(customHttpHeaders)
				.body("")
				.build();
		return httpRequest;
	}
	
	public PaypalOrderResponse processCaptureOrderResponse(ResponseEntity<String> httpResponse) {

		if(httpResponse.getStatusCode().is2xxSuccessful()) {

			PaypalOrderResponse paypalCaptureOrderResponse = parseCaptureOrderJsonResponse(httpResponse);

			if(paypalCaptureOrderResponse != null 
					&& paypalCaptureOrderResponse.getId() != null 
					&& paypalCaptureOrderResponse.getStatus() != null 
					&& paypalCaptureOrderResponse.getStatus().equalsIgnoreCase(COMPLETED)) {
				log.info("Paypal response is success");

				return paypalCaptureOrderResponse;
			}
		}

		//if 4xx or 5xx error
		if(httpResponse.getStatusCode().is4xxClientError() || httpResponse.getStatusCode().is5xxServerError()) {
			log.error("Received error response from Paypal: {}", httpResponse);

			PaypalError paypalError = parsePaypalError(httpResponse);

			if(paypalError != null) {
				String errorMessage = generateErrorMessage(paypalError);
				log.error("Paypal error details: {}", errorMessage);
				throw new PaypalProviderException(ErrorCodeEnum.PAYPAL_CAPTURE_ORDER_ERROR.getErrorCode(),
						errorMessage, HttpStatus.valueOf(httpResponse.getStatusCode().value()));
			}
		}
		
		log.error("Unexpected error occurred while capturing order. HTTP Response: {}", httpResponse);
		throw new PaypalProviderException(ErrorCodeEnum.PAYPAL_CAPTURE_ORDER_FAILED.getErrorCode(),
				ErrorCodeEnum.PAYPAL_CAPTURE_ORDER_FAILED.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	private PaypalOrderResponse parseCaptureOrderJsonResponse(ResponseEntity<String> httpResponse) {
		PaypalOrderResponse paypalCaptureOrderResponse = null;
		try {
			paypalCaptureOrderResponse = objectMapper
					.readValue(httpResponse.getBody(), PaypalOrderResponse.class);
		} 
		catch (Exception e) {
			// TODO Auto-generated catch block
			log.error("Error while parsing Paypal response: {}", e.getMessage(), e);
			throw new RuntimeException("Error while parsing Paypal response", e);
		}
		log.info("Parsed response from Paypal: {}", paypalCaptureOrderResponse);
		return paypalCaptureOrderResponse;
	}

	private PaypalError parsePaypalError(ResponseEntity<String> httpResponse) {

		PaypalError paypalError = null;

		try {
			paypalError = objectMapper.readValue(httpResponse.getBody(), PaypalError.class);
		} catch (Exception e) {
			log.error("Error while parsing Paypal error response: {}", e.getMessage(), e);
			throw new RuntimeException("Error while parsing Paypal error response", e);
		}
		log.error("Parsed Paypal error response: {}", paypalError);
		return paypalError;
	}

	private String generateErrorMessage(PaypalError paypalError) {

		List<String> messages = new ArrayList<>();

		addIfNotNull(messages, "error", paypalError.getError());
		addIfNotNull(messages, "errorDescription", paypalError.getErrorDescription());
		addIfNotNull(messages, "name", paypalError.getName());
		addIfNotNull(messages, "message", paypalError.getMessage());

		if (paypalError.getDetails() != null) {

			for (int i = 0; i < paypalError.getDetails().size(); i++) {

				PaypalError.Detail detail = paypalError.getDetails().get(i);

				String prefix = "details[" + i + "].";

				addIfNotNull(messages, prefix + "field", detail.getField());
				addIfNotNull(messages, prefix + "value", detail.getValue());
				addIfNotNull(messages, prefix + "location", detail.getLocation());
				addIfNotNull(messages, prefix + "issue", detail.getIssue());
				addIfNotNull(messages, prefix + "description", detail.getDescription());
			}
		}

		return String.join(" | ", messages);
	}

	private void addIfNotNull(List<String> messages, String field, String value) {

		if (value != null) {
			messages.add(field + " : " + value);
		}
	}
}
