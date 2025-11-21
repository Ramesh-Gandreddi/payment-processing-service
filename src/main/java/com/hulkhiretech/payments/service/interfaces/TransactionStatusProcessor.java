package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.service.dto.TransactionDto;

public interface TransactionStatusProcessor {

	public TransactionDto processStatus(TransactionDto txnDto);
}
