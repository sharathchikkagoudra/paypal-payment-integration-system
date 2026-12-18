package com.hulkhiretech.payment.constant;


public enum ErrorCodeEnum {

	GENERIC_ERROR("20000", "Unable to process the request due to an unexpected error."),
	INVALID_NAME("20001", "Name cannot be null"), 
	UNABLE_TO_CONNECT_EXTERNAL_SERVER("20002", "Unable to connect to external server. Please try again later."), 
	PAYPAL_CREATE_ORDER_FAILED("20003", "Paypal create order failed"), 
	PAYPAL_CREATE_ORDER_ERROR("20004", "<Paypal error occurred. Prepare Dynamic Error From Response>"), 
	PAYPAL_CAPTURE_ORDER_FAILED("20005", "Paypal capture order failed"), 
	PAYPAL_CAPTURE_ORDER_ERROR("20006", "<Paypal error occurred. Prepare Dynamic Error From Response>"), 
	UNEXPECTED_ERROR("20007", "An unexpected error occurred while initiating the payment."), 
	UNABLE_TO_CONNECT_TO_PAYPAL_PROVIDER("20008", "Unable to connect to Paypal Provider. Please try again later."),;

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
