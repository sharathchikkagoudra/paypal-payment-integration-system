package com.hulkhiretech.payment.service.impl.statusprocessor;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.entity.TransactionEntity;
import com.hulkhiretech.payment.repository.interfaces.TransactionRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CreatedStatusProcessor extends AbstractTxnStatusProcessor {

	public CreatedStatusProcessor(TransactionRepository transactionRepository, ModelMapper modelMapper) {
		super(modelMapper, transactionRepository);
	}

	@Override
	public TransactionDTO prosessStatusInternal(TransactionDTO dto) {
		log.info("Processing CreatedStatusProcessor with TransactionDTO: {}", dto);

		// Convert DTO to Entity using injected ModelMapper
		TransactionEntity entity = modelMapper.map(dto, TransactionEntity.class);

		// Log the whole entity
		log.info("Mapped TransactionEntity => {}", entity);

		// Persist (dummy) and log response
		int createResp = transactionRepository.createTransaction(entity);
		log.info("createTransaction response: {}", createResp);

		// Set the primary key returned from repository to the DTO
		dto.setId(createResp);
		log.info("Set transaction ID in DTO: {}", createResp);

		return dto;
	}

}
