package com.hulkhiretech.payment.service.factory;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payment.service.impl.statusprocessor.ApprovedStatusProcessor;
import com.hulkhiretech.payment.service.impl.statusprocessor.CreatedStatusProcessor;
import com.hulkhiretech.payment.service.impl.statusprocessor.FailedStatusProcessor;
import com.hulkhiretech.payment.service.impl.statusprocessor.InitiatedStatusProcessor;
import com.hulkhiretech.payment.service.impl.statusprocessor.PendingStatusProcessor;
import com.hulkhiretech.payment.service.impl.statusprocessor.SuccessStatusProcessor;
import com.hulkhiretech.payment.service.interfaces.TxnStatusProcessor;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TxnStatusFactory {
	
	private final ApplicationContext appContext;
	
	public TxnStatusProcessor getStatusProcessor(String txnStatus) {
		
		txnStatus = (txnStatus != null) ? txnStatus.trim() : null;

	    if (txnStatus == null) {
	        throw new IllegalArgumentException("Status ID cannot be null");
	    }

	    switch (txnStatus.toUpperCase()) {

	        case "CREATED":
	            return appContext.getBean(CreatedStatusProcessor.class);

	        case "INITIATED":
	            return appContext.getBean(InitiatedStatusProcessor.class);

	        case "PENDING":
	            return appContext.getBean(PendingStatusProcessor.class);

	        case "APPROVED":
	            return appContext.getBean(ApprovedStatusProcessor.class);

	        case "SUCCESS":
	            return appContext.getBean(SuccessStatusProcessor.class);

	        case "FAILED":
	            return appContext.getBean(FailedStatusProcessor.class);

	        default:
	            throw new IllegalArgumentException("Invalid status ID: " + txnStatus);
	    }
	}
	
}
