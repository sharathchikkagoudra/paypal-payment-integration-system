package com.hulkhiretech.payment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.pojo.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
	
	@ExceptionHandler(ProcessingException.class)
	public ResponseEntity<ErrorResponse> handlePaypalProviderException(ProcessingException ex) {
		log.error("PaypalProviderException occurred: "
				+ "errorCode={}, errorMessage={}", ex.getErrorCode(), ex.getErrorMessage());
		
		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorCode(ex.getErrorCode());
		errorResponse.setErrorMessage(ex.getErrorMessage());
		
		return ResponseEntity.status(ex.getHttpStatus()).body(errorResponse);
		// You can return a ResponseEntity with the appropriate status and body here
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
		log.error("Generic exception occurred: {}", ex.getMessage(), ex);
		
		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorCode(ErrorCodeEnum.GENERIC_ERROR.getErrorCode());
		errorResponse.setErrorMessage(ErrorCodeEnum.GENERIC_ERROR.getErrorMessage());
		
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
		// You can return a ResponseEntity with the appropriate status and body here
	}
}
