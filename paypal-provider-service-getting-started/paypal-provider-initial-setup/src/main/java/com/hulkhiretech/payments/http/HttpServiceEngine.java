package com.hulkhiretech.payments.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class HttpServiceEngine {
	
	private final RestClient restClient;
	
	public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest) {
		log.info("HttpServiceEngine: makeHttpCall called with HttpRequest: {}", httpRequest);
		
		try {
			ResponseEntity<String> httpResponse = restClient.method(httpRequest.getHttpMethod())
					  .uri(httpRequest.getUrl())
					  .headers((restClientHttpHeaders) -> restClientHttpHeaders.addAll(httpRequest.getHttpHeaders()))
					  .body(httpRequest.getBody())
					  .retrieve()
					  .toEntity(String.class);	
			log.info("HTTP Response: {}", httpResponse.getBody());
			
			return httpResponse;
		}
		// Handle specific exceptions like HttpClientErrorException, HttpServerErrorException, etc.
		catch (HttpClientErrorException | HttpServerErrorException e) {
			log.error("RestClientException occurred while making HTTP call: {}", e.getMessage(), e);
			
			if(e.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE || e.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
				log.error("External server is unavailable or timed out. Throwing PaypalProviderException.");
				throw new PaypalProviderException(ErrorCodeEnum.UNABLE_TO_CONNECT_EXTERNAL_SERVER.getErrorCode(), 
						ErrorCodeEnum.UNABLE_TO_CONNECT_EXTERNAL_SERVER.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
			}
			
			return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
		}
		catch (Exception e) {
			log.error("Exception occurred while making HTTP call: {}", e.getMessage(), e);
			throw new PaypalProviderException(ErrorCodeEnum.UNABLE_TO_CONNECT_EXTERNAL_SERVER.getErrorCode(), 
					ErrorCodeEnum.UNABLE_TO_CONNECT_EXTERNAL_SERVER.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
