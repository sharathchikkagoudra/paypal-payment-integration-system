package com.hulkhiretech.payment.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TransactionLogEntity {
	
	private Integer id;
	private Integer transactionId;
	private String txnFromStatus;
	private String txnToStatus;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}
