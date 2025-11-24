package com.hulkhiretech.payments.service.impl;



import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dao.interfaces.TransactionDao;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.paypalprovider.PPOrderResponse;
import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.pojo.PaymentResponse;
import com.hulkhiretech.payments.service.PaymentStatusService;
import com.hulkhiretech.payments.service.dto.TransactionDto;
import com.hulkhiretech.payments.service.entity.TransactionEntity;
import com.hulkhiretech.payments.service.helper.PPCreateOrderHelper;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

	private final PPCreateOrderHelper ppCreateOrderHelper;

	private final HttpServiceEngine httpServiceEngine;

    private final PaymentStatusService paymentStatusService;
    
    private final ModelMapper modelMapper;
    
    private final TransactionDao transactionDao;
	
	public PaymentResponse createPayment(CreatePaymentRequest createPaymentRequest) {
		log.info("Creating payment in PaymentServiceImpl..."
				+ "|| createPaymentRequest: {}", createPaymentRequest);
		
		
		 TransactionDto txnDto = modelMapper.map(
				 createPaymentRequest, TransactionDto.class);
		 
		 log.info("Mapped CreatePaymentRequest to TransactionDto: {}", txnDto);
		 
		 
		 int txnStatusId = 1; // CREATED
		 String txnReference = generateUniqueTxnReference();
		 
		 txnDto.setTxnStatusId(txnStatusId);
		 txnDto.setTxnReference(txnReference);
		 	 

		 TransactionDto response = paymentStatusService.processPayment(txnDto);
		
		log.info("Response from TransactionStatusProcessor: {}", response);
		
		//giving proper response to invoker
		PaymentResponse paymentRes = new PaymentResponse();
		paymentRes.setTxnReference(response.getTxnReference());
		paymentRes.setTxnStatusId(response.getTxnStatusId());
		log.info("Prepared PaymentResponse: {}", paymentRes);
		
		
		return paymentRes;
	}

	private String generateUniqueTxnReference() {
		return UUID.randomUUID().toString();
	}

	public PaymentResponse initiatePayment(String txnReference, 
			InitiatePaymentRequest initiatePaymentRequest) {
		log.info("Initiating payment in PaymentServiceImpl.. "
				+ "txnReference: {}| initiatePaymentRequest: {}", txnReference, initiatePaymentRequest);
		
		TransactionEntity txnEntity = transactionDao.getTransactionByTxnReference(txnReference); //DB CALL
		log.info("Fetched TransactionEntity from DB: {}", txnEntity);
		
		// use modelMapper to convert Entity to DTO
		TransactionDto txnDto = modelMapper.map(txnEntity, TransactionDto.class);
		log.info("Mapped TransactionEntity to TransactionDto: {}", txnDto);
		
		
		//update  txn status to INITIATED
		txnDto.setTxnStatusId(2); // INITIATED
		TransactionDto response = paymentStatusService.processPayment(txnDto);
		log.info("Response after processing INITIATED status: {}", response);
		
		//MAKE API CALL TO paypal-privider to createOrder API
		/*
		 * 1. Prepare HttpRequest - Done
		 * 2. pass to HttpServiceEngine
		 * 3. Process the response
		 * */

		HttpRequest httpReq = ppCreateOrderHelper.prepareHttpRequest(
				txnReference, initiatePaymentRequest, txnDto);
		log.info("Prepared HttpRequest for PayPalProvider Create Order: {}", httpReq);

		ResponseEntity<String> httpResponse =  httpServiceEngine.makeHttpCall(httpReq);
		log.info("HTTP Response from HttpServiceEngine : {}",httpResponse);	

		
		PPOrderResponse ppOrderResponse = ppCreateOrderHelper.processResponse(httpResponse);  //response handling
		log.info("Processed PayPal Order Response: {}", ppOrderResponse);
		
		
		//update txn status to PENDING and update providerReference
		txnDto.setTxnStatusId(3); // PENDING
		txnDto.setProviderReference(ppOrderResponse.getOrderId()); //orderId from PP response
		response = paymentStatusService.processPayment(txnDto);
		
		
		PaymentResponse paymentResponse = new PaymentResponse();
		paymentResponse.setTxnReference(txnDto.getTxnReference());
		paymentResponse.setTxnStatusId(txnDto.getTxnStatusId());
		paymentResponse.setProviderReference(ppOrderResponse.getOrderId());
		paymentResponse.setRedirectUrl(ppOrderResponse.getRedirectUrl());
		
		log.info("Final PaymentResponse to be returned: {}", paymentResponse);
		
		
		return paymentResponse;

	}

	public String capturePayment(String txnReference) {
		log.info("Capturing payment in PaymentServiceImpl.."
				+ " txnReference: {}", txnReference);
		return "Payment captured successfully from PaymentServiceImpl! " + txnReference;
	}

}
