package com.hulkhiretech.payment.service.impl.statusprocessor;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import com.hulkhiretech.payment.constant.TxnStatusEnum;
import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.entity.TransactionEntity;
import com.hulkhiretech.payment.entity.TransactionLogEntity;
import com.hulkhiretech.payment.repository.interfaces.TransactionLogRepository;
import com.hulkhiretech.payment.repository.interfaces.TransactionRepository;
import com.hulkhiretech.payment.service.interfaces.TxnStatusProcessor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractTxnStatusProcessor implements TxnStatusProcessor {
	
	protected final ModelMapper modelMapper;
	protected final TransactionRepository transactionRepository;
	
	@Autowired
	private TransactionLogRepository transactionLogRepository;
	
	public AbstractTxnStatusProcessor(ModelMapper modelMapper, TransactionRepository transactionRepository) {
		this.modelMapper = modelMapper;
		this.transactionRepository = transactionRepository;
	}

	@Override
	public TransactionDTO prosessStatus(TransactionDTO newDto) {
		log.info("Processing status in AbstractTxnStatusProcessor with TransactionDTO: {}", newDto);
		
		//Step 1: If previous status and the new status are same then don't update
		TransactionEntity existingEntity = transactionRepository.getTxnByTxnReference(newDto.getTxnReference());
		log.info("Fetched existing TransactionEntity from repository: {}", existingEntity);
		
		TxnStatusEnum existingStatus = existingEntity != null ? TxnStatusEnum.getById(existingEntity.getTxnStatusId()) : null;
		
		TxnStatusEnum newStatus = TxnStatusEnum.getByName(newDto.getTxnStatus());
		
		if (existingStatus != null && existingStatus.equals(newStatus)) {
			log.error("Existing status {} and new status {} are the same. No update will be performed.", existingStatus, newStatus);
			throw new RuntimeException("Existing status and new status are the same. No update will be performed.");
		}
		
		//Step 2: If previous status is in final state: SUCCESS / FAILED then don't process
		if (existingStatus != null && (existingStatus.equals(TxnStatusEnum.SUCCESS) || existingStatus.equals(TxnStatusEnum.FAILED))) {
			log.error("Existing status {} is in final state. No further processing will be performed.", existingStatus);
			throw new RuntimeException("Existing status is in final state. No further processing will be performed.");
		}
		
		//Step 3: Process the current status
		newDto = prosessStatusInternal(newDto);
		log.info("Processed status in AbstractTxnStatusProcessor, updated TransactionDTO: {}", newDto);
		
		//Step 4: Insert the row in the Txn log table
		TransactionLogEntity logEntity = new TransactionLogEntity();
		logEntity.setTransactionId(newDto.getId());
		logEntity.setTxnFromStatus(existingStatus != null ? existingStatus.getName() : "NA");
		logEntity.setTxnToStatus(newDto.getTxnStatus());
		
		transactionLogRepository.insertTxnLog(logEntity);
		log.info("Inserted transaction log entry: {}", logEntity);
		
		//Step 5: For final status raise kafka event
		
		
		return newDto;
	}
	
	public abstract TransactionDTO prosessStatusInternal(TransactionDTO dto);

}
