package com.hulkhiretech.payment.service;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.service.factory.TxnStatusFactory;
import com.hulkhiretech.payment.service.interfaces.TxnStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentStatusService {
	
	private final TxnStatusFactory txnStatusFactory;
	
	public TransactionDTO processStatus(TransactionDTO dto) {
		log.info("Processing status in PaymentStatusService: {}", dto);
		
		TxnStatusProcessor statusProcessor = txnStatusFactory.getStatusProcessor(dto.getTxnStatus());
		
		TransactionDTO response = statusProcessor.prosessStatus(dto);
		log.info("Processed status and received response: {}", response);
		
		return response;
	}
}
