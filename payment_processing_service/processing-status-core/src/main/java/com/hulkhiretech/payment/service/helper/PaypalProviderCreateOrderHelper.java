package com.hulkhiretech.payment.service.helper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.exception.ProcessingException;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.paypalprovider.CreateOrderReq;
import com.hulkhiretech.payment.paypalprovider.PPCreateOrderResponse;
import com.hulkhiretech.payment.paypalprovider.PPErrorResponse;
import com.hulkhiretech.payment.pojo.InitiateTxnReq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaypalProviderCreateOrderHelper {
	
	private static final String PAYER_ACTION_REQUIRED = "PAYER_ACTION_REQUIRED";

	private final ObjectMapper objectMapper;

	@Value("${paypal.provider.createOrder.url}")
	private String paypalProviderCreateOrderUrl;

	public HttpRequest prepareCreateOrderRequest(TransactionDTO dto, InitiateTxnReq request) {
		HttpHeaders customHttpHeaders = new HttpHeaders();
		customHttpHeaders.setContentType(MediaType.APPLICATION_JSON);

		CreateOrderReq createOrderReq = CreateOrderReq.builder()
				.returnUrl(request.getReturnUrl())
				.cancelUrl(request.getCancelUrl())
				.currencyCode(dto.getCurrency())
				.amount(dto.getAmount())
				.build();
		
		ObjectMapper objectMapper = new ObjectMapper();
		String jsonRequestBody = null;
		try {
			jsonRequestBody = objectMapper.writeValueAsString(createOrderReq);
		} catch (Exception e) {
			log.error("Error while serializing CreateOrderReq: {}", e.getMessage(), e);
			throw new RuntimeException("Error while serializing CreateOrderReq", e);
		}
		
		HttpRequest httpRequest = HttpRequest.builder()
				.httpMethod(HttpMethod.POST)
				.url(paypalProviderCreateOrderUrl)
				.httpHeaders(customHttpHeaders)
				.body(jsonRequestBody)
				.build();
		return httpRequest;
	}
	
	public PPCreateOrderResponse processCreateOrderResponse(ResponseEntity<String> httpResponse) {

		if(httpResponse.getStatusCode().is2xxSuccessful()) {

			PPCreateOrderResponse paypalCreateOrderResponse = parseCreateOrderJsonResponse(httpResponse);

			if(paypalCreateOrderResponse != null 
					&& paypalCreateOrderResponse.getOrderId() != null 
					&& paypalCreateOrderResponse.getPaypalStatus() != null
					&& paypalCreateOrderResponse.getRedirectUrl() != null
					&& paypalCreateOrderResponse.getPaypalStatus().equalsIgnoreCase(PAYER_ACTION_REQUIRED)) {
				log.info("Paypal response is success");

				return paypalCreateOrderResponse;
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
		throw new ProcessingException(ErrorCodeEnum.PAYPAL_CREATE_ORDER_FAILED.getErrorCode(),
				ErrorCodeEnum.PAYPAL_CREATE_ORDER_FAILED.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	private PPCreateOrderResponse parseCreateOrderJsonResponse(ResponseEntity<String> httpResponse) {
		PPCreateOrderResponse paypalCreateOrderResponse = null;
		try {
			paypalCreateOrderResponse = objectMapper
					.readValue(httpResponse.getBody(), PPCreateOrderResponse.class);
		} 
		catch (Exception e) {
			// TODO Auto-generated catch block
			log.error("Error while parsing Paypal response: {}", e.getMessage(), e);
			throw new RuntimeException("Error while parsing Paypal response", e);
		}
		log.info("Parsed response from Paypal: {}", paypalCreateOrderResponse);
		return paypalCreateOrderResponse;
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
