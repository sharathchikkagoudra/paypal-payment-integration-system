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
import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypal.PaypalCreateOrderRequest;
import com.hulkhiretech.payments.paypal.PaypalOrderResponse;
import com.hulkhiretech.payments.paypal.PaypalError;
import com.hulkhiretech.payments.pojo.CreateOrderReq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateOrderHelper {
	
	private static final String PAYER_ACTION_REQUIRED = "PAYER_ACTION_REQUIRED";

	@Value("${paypal.createOrder.url}")
	private String createOrderUrl;
	
	private final ObjectMapper objectMapper;

	public HttpRequest prepareCreateOrderRequest(CreateOrderReq createOrderReq) {
		HttpHeaders customHttpHeaders = new HttpHeaders();
		customHttpHeaders.add("PayPal-Request-Id", UUID.randomUUID().toString());
		customHttpHeaders.setContentType(MediaType.APPLICATION_JSON);
		//Note: We will add AccessToken in PaypalClient

		// 1. Build ExperienceContext
		PaypalCreateOrderRequest.ExperienceContext experienceContext =
				PaypalCreateOrderRequest.ExperienceContext.builder()
				.paymentMethodPreference(Constant.IMMEDIATE_PAYMENT_REQUIRED)
				.landingPage(Constant.LOGIN)
				.shippingPreference(Constant.NO_SHIPPING)
				.userAction(Constant.PAY_NOW)
				.returnUrl(createOrderReq.getReturnUrl())
				.cancelUrl(createOrderReq.getCancelUrl())
				.build();

		// 2. Build Paypal
		PaypalCreateOrderRequest.Paypal paypal =
				PaypalCreateOrderRequest.Paypal.builder()
				.experienceContext(experienceContext)
				.build();

		// 3. Build PaymentSource
		PaypalCreateOrderRequest.PaymentSource paymentSource =
				PaypalCreateOrderRequest.PaymentSource.builder()
				.paypal(paypal)
				.build();

		// 4. Build Amount
		PaypalCreateOrderRequest.Amount amount =
				PaypalCreateOrderRequest.Amount.builder()
				.currencyCode(createOrderReq.getCurrencyCode())
				.value(createOrderReq.getAmount())
				.build();

		// 5. Build PurchaseUnit
		PaypalCreateOrderRequest.PurchaseUnit purchaseUnit =
				PaypalCreateOrderRequest.PurchaseUnit.builder()
				.amount(amount)
				.build();

		// 6. Build Main PaypalCreateOrderRequest
		PaypalCreateOrderRequest request =
				PaypalCreateOrderRequest.builder()
				.intent(Constant.CAPTURE)
				.paymentSource(paymentSource)
				.purchaseUnits(List.of(purchaseUnit))
				.build();

		ObjectMapper objectMapper = new ObjectMapper();
		String jsonRequestBody = null;

		try {
			// Convert the request object to JSON string
			jsonRequestBody = objectMapper.writeValueAsString(request);
			log.info("Request body for createOrder: {}", jsonRequestBody);
		} catch (Exception e) {
			log.error("Error while processing PaypalCreateOrderRequest: {}", e.getMessage());
			throw new RuntimeException("Error while processing PaypalCreateOrderRequest: " + e.getMessage());
		}

		HttpRequest httpRequest = HttpRequest.builder()
				.httpMethod(HttpMethod.POST)
				.url(createOrderUrl)
				.httpHeaders(customHttpHeaders)
				.body(jsonRequestBody)
				.build();
		return httpRequest;
	}
	
	public PaypalOrderResponse processCreateOrderResponse(ResponseEntity<String> httpResponse) {

		if(httpResponse.getStatusCode().is2xxSuccessful()) {

			PaypalOrderResponse paypalCreateOrderResponse = parseCreateOrderJsonResponse(httpResponse);

			if(paypalCreateOrderResponse != null 
					&& paypalCreateOrderResponse.getId() != null 
					&& paypalCreateOrderResponse.getStatus() != null 
					&& paypalCreateOrderResponse.getStatus().equalsIgnoreCase(PAYER_ACTION_REQUIRED)) {
				log.info("Paypal response is success");

				return paypalCreateOrderResponse;
			}
		}

		//if 4xx or 5xx error
		if(httpResponse.getStatusCode().is4xxClientError() || httpResponse.getStatusCode().is5xxServerError()) {
			log.error("Received error response from Paypal: {}", httpResponse);

			PaypalError paypalError = parsePaypalError(httpResponse);

			if(paypalError != null) {
				String errorMessage = generateErrorMessage(paypalError);
				log.error("Paypal error details: {}", errorMessage);
				throw new PaypalProviderException(ErrorCodeEnum.PAYPAL_CREATE_ORDER_ERROR.getErrorCode(),
						errorMessage, HttpStatus.valueOf(httpResponse.getStatusCode().value()));
			}
		}
		throw new PaypalProviderException(ErrorCodeEnum.PAYPAL_CREATE_ORDER_FAILED.getErrorCode(),
				ErrorCodeEnum.PAYPAL_CREATE_ORDER_FAILED.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	private PaypalOrderResponse parseCreateOrderJsonResponse(ResponseEntity<String> httpResponse) {
		PaypalOrderResponse paypalCreateOrderResponse = null;
		try {
			paypalCreateOrderResponse = objectMapper
					.readValue(httpResponse.getBody(), PaypalOrderResponse.class);
		} 
		catch (Exception e) {
			// TODO Auto-generated catch block
			log.error("Error while parsing Paypal response: {}", e.getMessage(), e);
			throw new RuntimeException("Error while parsing Paypal response", e);
		}
		log.info("Parsed response from Paypal: {}", paypalCreateOrderResponse);
		return paypalCreateOrderResponse;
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
