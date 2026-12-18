package com.hulkhiretech.payment.service.impl;

import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.constant.TxnStatusEnum;
import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.entity.TransactionEntity;
import com.hulkhiretech.payment.exception.ProcessingException;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.paypalprovider.PPCaptureOrderResponse;
import com.hulkhiretech.payment.paypalprovider.PPCreateOrderResponse;
import com.hulkhiretech.payment.pojo.CreateTxnReq;
import com.hulkhiretech.payment.pojo.InitiateTxnReq;
import com.hulkhiretech.payment.pojo.PaymentResponse;
import com.hulkhiretech.payment.repository.interfaces.TransactionRepository;
import com.hulkhiretech.payment.service.PaymentStatusService;
import com.hulkhiretech.payment.service.client.PaypalProviderClient;
import com.hulkhiretech.payment.service.helper.PaypalProviderCaptureOrderHelper;
import com.hulkhiretech.payment.service.helper.PaypalProviderCreateOrderHelper;
import com.hulkhiretech.payment.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentStatusService statusService;
    private final ModelMapper modelMapper;
    private final TransactionRepository transactionRepository;
    private final PaypalProviderClient paypalProviderClient;
    private final PaypalProviderCreateOrderHelper paypalProviderCreateOrderHelper;
    private final PaypalProviderCaptureOrderHelper paypalProviderCaptureOrderHelper;

    @Override
    public PaymentResponse createPayment(CreateTxnReq request) {

        log.info("Processing createPayment in PaymentServiceImpl with request: {}", request);

        TransactionDTO dto = prepareTxnDTOFromRequest(request);

        dto.setTxnStatus(TxnStatusEnum.CREATED.getName());

        String txnReference = UUID.randomUUID().toString();

        log.info("Generated transaction reference: {}", txnReference);

        dto.setTxnReference(txnReference);

        TransactionDTO response = statusService.processStatus(dto);

        log.info("Received response from PaymentStatusService: {}", response);

        // Create PaymentResponse and populate with values from final dto response
        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setTxnReference(response.getTxnReference());
        paymentResponse.setTxnStatus(response.getTxnStatus());
        
        log.info("PaymentResponse created with txnReference: {} and txnStatusId: {}", 
                 paymentResponse.getTxnReference(), paymentResponse.getTxnStatus());

        return paymentResponse;
    }

    private TransactionDTO prepareTxnDTOFromRequest(CreateTxnReq request) {

        TransactionDTO dto = modelMapper.map(request, TransactionDTO.class);

        return dto;
    }
    
    /**1.Make DB call to get the transaction details based on txnReference
     * 2. Update the status to INITIATED
	 * 3. Call create-order api of paypal-provider MS
	 * 4. Once successful, update the status to PENDING in DB
	 * 5. Return the response to the controller
	 */
	@Override
	public PaymentResponse initiatePayment(String txnReference, InitiateTxnReq request) {
		log.info("Initiating payment for transaction reference: {}", txnReference);
		
		TransactionEntity entity = transactionRepository.getTxnByTxnReference(txnReference);
		log.info("Fetched transaction entity from DB: {}", entity);
		
		//convert entity to TransactionDTO
		TransactionDTO dto = modelMapper.map(entity, TransactionDTO.class);
		log.info("Mapped TransactionEntity to TransactionDTO: {}", dto);
		
		dto.setTxnStatus(TxnStatusEnum.INITIATED.getName());
		log.info("Updated transaction status to INITIATED for transaction reference: {}", txnReference);
		
		dto = statusService.processStatus(dto);
		log.info("Processed status in PaymentStatusService, received TransactionDTO: {}", dto);
		
		HttpRequest httpRequest = paypalProviderCreateOrderHelper.prepareCreateOrderRequest(dto, request);
		log.info("Prepared HttpRequest for create-order API call to paypal-provider MS: {}", httpRequest);
		
		try {
			
			ResponseEntity<String> httpResponse = paypalProviderClient.makeCall(httpRequest);
			log.info("Received HTTP response from PaypalProviderClient: {}", httpResponse);
			
			PPCreateOrderResponse successResponseObj = paypalProviderCreateOrderHelper.processCreateOrderResponse(httpResponse);
			log.info("Processed create-order response from PaypalProviderClient, received PPCreateOrderResponse: {}", successResponseObj);
					
			// After successful response from paypal-provider MS, update the status to PENDING
			dto.setTxnStatus(TxnStatusEnum.PENDING.getName());
			dto.setProviderReference(successResponseObj.getOrderId());
			dto = statusService.processStatus(dto);
			log.info("Updated transaction status to PENDING in PaymentStatusService, received TransactionDTO: {}", dto);
			
			PaymentResponse response = new PaymentResponse();
			response.setTxnReference(dto.getTxnReference());
			response.setTxnStatus(dto.getTxnStatus());
			response.setProviderReference(dto.getProviderReference());
			response.setRedirectUrl(successResponseObj.getRedirectUrl()); 
			
			return response;
			
		}catch (ProcessingException e) {
			log.error("Exception occurred while initiating payment for transaction reference {}: {}", txnReference, e.getMessage(), e);
			
			dto.setTxnStatus(TxnStatusEnum.FAILED.getName());
			dto.setErrorCode(e.getErrorCode());
			dto.setErrorMessage(e.getErrorMessage());
			
			statusService.processStatus(dto);
			log.info("Updated transaction status to FAILED in PaymentStatusService for transaction reference: {}", txnReference);
			throw e;
		}catch (Exception e) {
			log.error("Unexpected exception occurred while initiating payment for transaction reference {}: {}", txnReference, e.getMessage(), e);
			
			dto.setTxnStatus(TxnStatusEnum.FAILED.getName());
			dto.setErrorCode(ErrorCodeEnum.UNEXPECTED_ERROR.getErrorCode());
			dto.setErrorMessage(ErrorCodeEnum.UNEXPECTED_ERROR.getErrorMessage());
			
			statusService.processStatus(dto);
			log.info("Updated transaction status to FAILED in PaymentStatusService for transaction reference: {}", txnReference);
			throw new ProcessingException(ErrorCodeEnum.UNEXPECTED_ERROR.getErrorCode(), 
					ErrorCodeEnum.UNEXPECTED_ERROR.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}

	@Override
	public PaymentResponse capturePayment(String txnReference) {
		log.info("Capturing payment for transaction reference: {}", txnReference);
		
		TransactionEntity entity = transactionRepository.getTxnByTxnReference(txnReference);
		log.info("Fetched transaction entity from DB: {}", entity);
		
		//convert entity to TransactionDTO
		TransactionDTO dto = modelMapper.map(entity, TransactionDTO.class);
		log.info("Mapped TransactionEntity to TransactionDTO: {}", dto);
		
		dto.setTxnStatus(TxnStatusEnum.APPROVED.getName());
		log.info("Updated transaction status to APPROVED for transaction reference: {}", txnReference);
		
		dto = statusService.processStatus(dto);
		log.info("Processed status in PaymentStatusService, received TransactionDTO: {}", dto);
		
		HttpRequest httpRequest = paypalProviderCaptureOrderHelper.prepareCaptureOrderRequest(dto.getProviderReference());
		log.info("Prepared HttpRequest for capture-order API call to paypal-provider MS: {}", httpRequest);
		
		//TODO: Call capture-order api of paypal-provider MS and handle the response accordingly
		try {
			ResponseEntity<String> httpResponse = paypalProviderClient.makeCall(httpRequest);
			log.info("Received HTTP response from PaypalProviderClient: {}", httpResponse);
			
			PPCaptureOrderResponse successResponseObj = paypalProviderCaptureOrderHelper.processCaptureOrderResponse(httpResponse);
			log.info("Processed capture-order response from PaypalProviderClient, received PPCaptureOrderResponse: {}", successResponseObj);
			
			// After successful response from paypal-provider MS, update the status to SUCCESS
			dto.setTxnStatus(TxnStatusEnum.SUCCESS.getName());
			TransactionDTO processStatus = statusService.processStatus(dto);
			log.info("Updated transaction status to SUCCESS in PaymentStatusService, received TransactionDTO: {}", processStatus);
			
			PaymentResponse response = new PaymentResponse();
			response.setTxnReference(dto.getTxnReference());
			response.setProviderReference(dto.getProviderReference());
			response.setTxnStatus(dto.getTxnStatus());
			
			return response;
			
		}catch (ProcessingException e) {
			log.error("Exception occurred while capturing payment for transaction reference {}: {}", txnReference, e.getMessage(), e);
			//Note: Don't update the status to FAILED here, as the capture-order API call failed, 
			//but the transaction is still in APPROVED state. Let the RECON process will take care of it.
			throw e;
		}catch (Exception e) {
			log.error("Unexpected exception occurred while capturing payment for transaction reference {}: {}", txnReference, e.getMessage(), e);
			//Note: Don't update the status to FAILED here, as the capture-order API call failed, 
			//but the transaction is still in APPROVED state. Let the RECON process will take care of it.
			throw new ProcessingException(ErrorCodeEnum.UNEXPECTED_ERROR.getErrorCode(), 
					ErrorCodeEnum.UNEXPECTED_ERROR.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}