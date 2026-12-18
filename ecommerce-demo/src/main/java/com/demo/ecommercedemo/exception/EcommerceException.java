package com.demo.ecommercedemo.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class EcommerceException extends RuntimeException {
	private final String errorCode;
    private final String errorMessage;
    private final HttpStatus httpStatus;
    
    public EcommerceException(String errorCode, String errorMessage, HttpStatus httpStatus) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.httpStatus = httpStatus;
    }

}
