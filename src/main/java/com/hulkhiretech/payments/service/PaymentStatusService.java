package com.hulkhiretech.payments.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.ProcessingServiceException;
import com.hulkhiretech.payments.service.dto.TransactionDto;
import com.hulkhiretech.payments.service.factory.PaymentStatusFactory;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentStatusService {
	 
    private final PaymentStatusFactory paymentStatusFactory;
	
	public TransactionDto processPayment(TransactionDto txnDto) {
		log.info("Processing payment status for statusId: {}", txnDto);
	    
		int statusId = txnDto.getTxnStatusId();

		TransactionStatusProcessor processor =	
				paymentStatusFactory.getStatusProcessor(statusId); //it returns object based on statusId which is CreatedStatusProcessor, InitiatedStatusProcessor etc.
		
		if (processor == null) {
			log.error("No TransactionStatusProcessor found for statusId: {}", statusId);
		    throw new ProcessingServiceException(
		    		ErrorCodeEnum.NO_STATUS_PROCESSOR_FOUND.getErrorCode(),
		    		ErrorCodeEnum.NO_STATUS_PROCESSOR_FOUND.getErrorMessage(),
		    		HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
		
		TransactionDto response = processor.processStatus(txnDto); 
		log.info("Processed payment status response: {}", response);
		
		return response;
	}
	
	
}
