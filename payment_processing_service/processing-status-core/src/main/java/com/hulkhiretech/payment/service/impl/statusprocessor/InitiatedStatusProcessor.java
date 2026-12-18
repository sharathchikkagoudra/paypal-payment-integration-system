package com.hulkhiretech.payment.service.impl.statusprocessor;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.entity.TransactionEntity;
import com.hulkhiretech.payment.repository.interfaces.TransactionRepository;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class InitiatedStatusProcessor extends AbstractTxnStatusProcessor {
	
	public InitiatedStatusProcessor(TransactionRepository transactionRepository, ModelMapper modelMapper) {
		super(modelMapper, transactionRepository);
	}
	
	@Override
	public TransactionDTO prosessStatusInternal(TransactionDTO dto) {
		log.info("Processing InitiatedStatusProcessor with TransactionDTO: {}", dto);
		
		TransactionEntity entity = modelMapper.map(dto, TransactionEntity.class);
		log.info("Mapped TransactionDTO to TransactionEntity: {}", entity);
		
		Boolean isUpdate = transactionRepository.updateTransaction(entity);
		
		if(!isUpdate) {
			log.error("Failed to update transaction for TransactionDTO: {}", dto);
		} else {
			log.info("Successfully updated transaction for TransactionDTO: {}", dto);
		}
		
		return dto;
	}

}
