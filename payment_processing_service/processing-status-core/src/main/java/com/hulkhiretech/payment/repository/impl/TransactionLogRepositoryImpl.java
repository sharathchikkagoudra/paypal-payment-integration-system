package com.hulkhiretech.payment.repository.impl;

import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.hulkhiretech.payment.entity.TransactionLogEntity;
import com.hulkhiretech.payment.repository.interfaces.TransactionLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@RequiredArgsConstructor
@Slf4j
public class TransactionLogRepositoryImpl implements TransactionLogRepository {
	
	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	@Override
	public int insertTxnLog(TransactionLogEntity entity) {
		log.info("Inserting transaction log into the database with TransactionLogEntity: {}", entity);
		
		final String sql = "INSERT INTO payments.transaction_log (transaction_id, txn_from_status, txn_to_status) " +
		                   "VALUES (:transactionId, :txnFromStatus, :txnToStatus)";
		
		BeanPropertySqlParameterSource paramSource = new BeanPropertySqlParameterSource(entity);
		
		KeyHolder keyHolder = new GeneratedKeyHolder();
		
		try {
			namedParameterJdbcTemplate.update(sql, paramSource, keyHolder);
			Number key = keyHolder.getKey();
			if(key == null) {
				log.error("Failed to retrieve generated key after inserting transaction log.");
				return -1;
			}
			int generatedId = key.intValue();
			log.info("Successfully inserted transaction log with generated ID: {}", generatedId);
			return generatedId;
		}
		catch (Exception e) {
			log.error("Error occurred while inserting transaction log: {}", e.getMessage(), e);
			return -1;
		}
	}
	
}
