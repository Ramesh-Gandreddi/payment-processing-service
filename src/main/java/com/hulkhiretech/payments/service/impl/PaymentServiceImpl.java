package com.hulkhiretech.payments.service.impl;



import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.pojo.PaymentResponse;
import com.hulkhiretech.payments.service.PaymentStatusService;
import com.hulkhiretech.payments.service.dto.TransactionDto;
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

	public String initiatePayment(String txnReference, 
			InitiatePaymentRequest initiatePaymentRequest) {
		log.info("Initiating payment in PaymentServiceImpl.. "
				+ "txnReference: {}| initiatePaymentRequest: {}", txnReference, initiatePaymentRequest);

		//MAKE API CALL TO paypal-privider to createOrder API
		/*
		 * 1. Prepare HttpRequest - Done
		 * 2. pass to HttpServiceEngine
		 * 3. Process the response
		 * */

		HttpRequest httpReq = ppCreateOrderHelper.prepareHttpRequest(
				txnReference, initiatePaymentRequest);
		log.info("Prepared HttpRequest for PayPalProvider Create Order: {}", httpReq);

		ResponseEntity<String> httpResponse =  httpServiceEngine.makeHttpCall(httpReq);

		log.info("HTTP Response from HttpServiceEngine : {}",httpResponse);	

		return "Payment initiated successfully from Service! "
		+ "- " + txnReference
		+ " | " +initiatePaymentRequest
		+ " | " +httpResponse.getBody();

	}

	public String capturePayment(String txnReference) {
		log.info("Capturing payment in PaymentServiceImpl.."
				+ " txnReference: {}", txnReference);
		return "Payment captured successfully from PaymentServiceImpl! " + txnReference;
	}

}
