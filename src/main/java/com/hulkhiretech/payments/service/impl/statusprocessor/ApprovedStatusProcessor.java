package com.hulkhiretech.payments.service.impl.statusprocessor;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.service.dto.TransactionDto;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ApprovedStatusProcessor implements TransactionStatusProcessor {

	@Override
	public TransactionDto processStatus(TransactionDto txnDto) {
		log.info("Processing 'APPROVED' status for txnDto: {}", txnDto);
		// TODO Auto-generated method stub
		
		return txnDto;
				
	}

}
