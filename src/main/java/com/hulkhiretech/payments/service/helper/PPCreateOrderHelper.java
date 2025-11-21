package com.hulkhiretech.payments.service.helper;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypalprovider.PPCreateOrderReq;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PPCreateOrderHelper {
	
	private final JsonUtil jsonUtil;

	public HttpRequest prepareHttpRequest(
			String txnReference, InitiatePaymentRequest initiatePaymentRequest) {
		log.info("Preparing HttpRequest for PP Create Order.."
				+ " txnReference: {} | initiatePaymentRequest: {}",
				txnReference, initiatePaymentRequest);
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		
		
		PPCreateOrderReq ppCreateOrderReq = new PPCreateOrderReq();
		ppCreateOrderReq.setAmount(1.05);
		ppCreateOrderReq.setCurrencyCode("USD");
		ppCreateOrderReq.setCancelUrl(initiatePaymentRequest.getCancelUrl());
		ppCreateOrderReq.setReturnUrl(initiatePaymentRequest.getSuccessUrl());
		
		String requestAsJson = jsonUtil.toJson(ppCreateOrderReq);

		//create HttpRequest
		HttpRequest httpRequest = new HttpRequest();
		httpRequest.setMethod(HttpMethod.POST);

		httpRequest.setUrl("http://localHost:8083/orders");
		httpRequest.setHeaders(headers);
		httpRequest.setBody(requestAsJson);
		
		log.info("Prepared HttpRequest for PP Create Order: {}", httpRequest);
		return httpRequest;

	}
	
	

}
