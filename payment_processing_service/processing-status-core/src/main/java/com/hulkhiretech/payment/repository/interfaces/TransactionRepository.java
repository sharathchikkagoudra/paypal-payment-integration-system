package com.hulkhiretech.payment.repository.interfaces;

import com.hulkhiretech.payment.entity.TransactionEntity;

/**
 * Repository interface for transaction persistence operations.
 */
public interface TransactionRepository {

    /**
     * Persist the given transaction entity and return a generated id or status code.
     * Implementation may vary; test/dummy impl should return a fixed value.
     */
    int createTransaction(TransactionEntity entity);
    
    TransactionEntity getTxnByTxnReference(String txnReference);
    
    Boolean updateTransaction(TransactionEntity entity);

}
