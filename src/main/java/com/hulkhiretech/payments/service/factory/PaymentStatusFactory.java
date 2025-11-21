package com.hulkhiretech.payments.service.factory;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payments.service.impl.statusprocessor.ApprovedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessor.CreatedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessor.FailedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessor.InitiatedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessor.PendingStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessor.SuccessStatusProcessor;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentStatusFactory {
	
	
	private final ApplicationContext applicationContext;
	
//	private final CreatedStatusProcessor createdStatusProcessor;
//	
//	private final InitiatedStatusProcessor initiatedStatusProcessor;
//	private final FailedStatusProcessor failedStatusProcessor;
//	 private final SuccessStatusProcessor successStatusProcessor;
//	 private final PendingStatusProcessor pendingStatusProcessor;
//	 private final ApprovedStatusProcessor approvedStatusProcessor;

	public TransactionStatusProcessor getStatusProcessor(int statusId) {
	    log.info("Getting status processor for statusId: {}", statusId);	
	
	    //switch based on statusId. if statusId = 1 return CreatedStatusProcessor object
	    switch (statusId) {
	        case 1:
	           log.info("Returning CreatedStatusProcessor for statusId: {}", statusId);
	           return applicationContext.getBean(CreatedStatusProcessor.class); 
	        case 2:
	           log.info("Returning InitiatedStatusProcessor for statusId: {}", statusId);
	           return applicationContext.getBean(InitiatedStatusProcessor.class);
	          
	        	  
	           
	        default:
	           log.warn("No processor found for statusId: {}", statusId);
	           return null;
	
	}
}
	}
