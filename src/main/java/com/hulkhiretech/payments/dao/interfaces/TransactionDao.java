package com.hulkhiretech.payments.dao.interfaces;

import com.hulkhiretech.payments.service.dto.TransactionDto;
import com.hulkhiretech.payments.service.entity.TransactionEntity;

public interface TransactionDao {

	public TransactionEntity createTransaction(TransactionEntity tranction);
	
	public TransactionEntity getTransactionByTxnReference(String txnReference);
	
	public void updateTransaction(TransactionEntity transaction);
	
}
