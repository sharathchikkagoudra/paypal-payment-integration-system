package com.hulkhiretech.payments.constant;


public enum ErrorCodeEnum {

	GENERIC_ERROR("30000", "Unable to process the request due to an unexpected error."),
	INVALID_NAME("30001", "Name cannot be null"), 
	UNABLE_TO_CONNECT_EXTERNAL_SERVER("30002", "Unable to connect to external server. Please try again later."), 
	PAYPAL_CREATE_ORDER_FAILED("30003", "Paypal create order failed"), 
	PAYPAL_CREATE_ORDER_ERROR("30004", "<Paypal error occurred. Prepare Dynamic Error From Response>"), 
	PAYPAL_CAPTURE_ORDER_FAILED("30005", "Paypal capture order failed"), 
	PAYPAL_CAPTURE_ORDER_ERROR("30006", "<Paypal error occurred. Prepare Dynamic Error From Response>"),;

	private final String errorCode;
	private final String errorMessage;

	ErrorCodeEnum(String errorCode, String errorMessage) {
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

}
