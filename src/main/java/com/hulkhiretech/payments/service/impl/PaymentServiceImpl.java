package com.hulkhiretech.payments.service.impl;



import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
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
	
	public String createPayment(CreatePaymentRequest createPaymentRequest) {
       log.info("Creating payment in PaymentServiceImpl..."
       		+ "|| createPaymentRequest: {}", createPaymentRequest);
		return "Payment created successfully from PaymentServiceImpl!" + createPaymentRequest ;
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
