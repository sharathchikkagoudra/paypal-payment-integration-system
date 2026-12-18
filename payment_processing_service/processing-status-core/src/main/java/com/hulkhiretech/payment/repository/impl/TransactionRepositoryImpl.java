package com.hulkhiretech.payment.repository.impl;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.hulkhiretech.payment.entity.TransactionEntity;
import com.hulkhiretech.payment.repository.interfaces.TransactionRepository;

/**
 * Repository implementation for {@link TransactionRepository} using NamedParameterJdbcTemplate.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class TransactionRepositoryImpl implements TransactionRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public int createTransaction(TransactionEntity entity) {
        // Log the incoming entity for debugging purposes
        log.info("TransactionRepository.createTransaction called with entity={}", entity);

        // SQL INSERT statement
        String sql = "INSERT INTO payments.`transaction` " +
                "(user_id, payment_method_id, provider_id, payment_type_id, txn_status_id, " +
                "amount, currency, merchant_transaction_reference, txn_reference, provider_reference, " +
                "error_code, error_message, retry_count) " +
                "VALUES " +
                "(:userId, :paymentMethodId, :providerId, :paymentTypeId, :txnStatusId, " +
                ":amount, :currency, :merchantTransactionReference, :txnReference, :providerReference, " +
                ":errorCode, :errorMessage, :retryCount)";

        // Create MapSqlParameterSource and add values directly
        MapSqlParameterSource paramSource = new MapSqlParameterSource()
                .addValue("userId", entity.getUserId())
                .addValue("paymentMethodId", entity.getPaymentMethodId())
                .addValue("providerId", entity.getProviderId())
                .addValue("paymentTypeId", entity.getPaymentTypeId())
                .addValue("txnStatusId", entity.getTxnStatusId())
                .addValue("amount", entity.getAmount())
                .addValue("currency", entity.getCurrency())
                .addValue("merchantTransactionReference", entity.getMerchantTransactionReference())
                .addValue("txnReference", entity.getTxnReference())
                .addValue("providerReference", entity.getProviderReference())
                .addValue("errorCode", entity.getErrorCode())
                .addValue("errorMessage", entity.getErrorMessage())
                .addValue("retryCount", entity.getRetryCount());

        // Execute insert and get generated key
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rowsAffected = namedParameterJdbcTemplate.update(sql, paramSource, keyHolder);

        log.info("Insert operation completed. Rows affected: {}", rowsAffected);

        // Return generated ID or rowsAffected count
        if (rowsAffected > 0 && keyHolder.getKey() != null) {
            int generatedId = keyHolder.getKey().intValue();
            log.info("Generated transaction ID: {}", generatedId);
            return generatedId;
        }

        return rowsAffected;
    }

	@Override
	public TransactionEntity getTxnByTxnReference(String txnReference) {

	    String sql = """
	            SELECT
	                id,
	                user_id,
	                payment_method_id,
	                provider_id,
	                payment_type_id,
	                txn_status_id,
	                amount,
	                currency,
	                merchant_transaction_reference,
	                txn_reference,
	                provider_reference,
	                error_code,
	                error_message,
	                created_at,
	                updated_at,
	                retry_count
	            FROM transaction
	            WHERE txn_reference = :txnReference
	            """;

	    MapSqlParameterSource params = new MapSqlParameterSource();
	    params.addValue("txnReference", txnReference);

	    try {
	        return namedParameterJdbcTemplate.queryForObject(
	                sql,
	                params,
	                new BeanPropertyRowMapper<>(TransactionEntity.class)
	        );
	    } catch (Exception e) {
	        log.error("Error fetching transaction by txnReference: {}", txnReference, e);
	        return null;
	    }
	}

	@Override
	public Boolean updateTransaction(TransactionEntity entity) {
		log.info("TransactionRepository.updateTransaction called with entity id={}", entity.getId());

		String sql = "UPDATE payments.`transaction` " +
				"SET txn_status_id = :txnStatusId, " +
				"provider_reference = :providerReference, " +
				"error_code = :errorCode, " +
				"error_message = :errorMessage, " +
				"retry_count = :retryCount " +
				"WHERE id = :id";

		MapSqlParameterSource paramSource = new MapSqlParameterSource()
				.addValue("id", entity.getId())
				.addValue("txnStatusId", entity.getTxnStatusId())
				.addValue("providerReference", entity.getProviderReference())
				.addValue("errorCode", entity.getErrorCode())
				.addValue("errorMessage", entity.getErrorMessage())
				.addValue("retryCount", entity.getRetryCount());

		try {
			int rowsAffected = namedParameterJdbcTemplate.update(sql, paramSource);
			log.info("Update operation completed. Rows affected: {}", rowsAffected);
			return rowsAffected > 0;
		} catch (Exception e) {
			log.error("Error updating transaction with id: {}", entity.getId(), e);
			return false;
		}
	}
}