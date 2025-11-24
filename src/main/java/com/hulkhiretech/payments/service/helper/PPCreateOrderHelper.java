package com.hulkhiretech.payments.service.helper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.ProcessingServiceException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypalprovider.PPCreateOrderReq;
import com.hulkhiretech.payments.paypalprovider.PPErrorResponse;
import com.hulkhiretech.payments.paypalprovider.PPOrderResponse;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.service.dto.TransactionDto;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PPCreateOrderHelper {

	private final JsonUtil jsonUtil;

	@Value("${paypalprovider.create.order.url}")
	private String paypalProviderCreateOrderUrl;

	public HttpRequest prepareHttpRequest(
			String txnReference, InitiatePaymentRequest initiatePaymentRequest, TransactionDto txnDto) {
		log.info("Preparing HttpRequest for PP Create Order.."
				+ " txnReference: {} | initiatePaymentRequest: {}",
				txnReference, initiatePaymentRequest, txnDto);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);


		PPCreateOrderReq ppCreateOrderReq = new PPCreateOrderReq();
		ppCreateOrderReq.setAmount(txnDto.getAmount().doubleValue());
		ppCreateOrderReq.setCurrencyCode(txnDto.getCurrency());
		ppCreateOrderReq.setCancelUrl(initiatePaymentRequest.getCancelUrl());
		ppCreateOrderReq.setReturnUrl(initiatePaymentRequest.getSuccessUrl());

		String requestAsJson = jsonUtil.toJson(ppCreateOrderReq);

		//create HttpRequest
		HttpRequest httpRequest = new HttpRequest();
		httpRequest.setMethod(HttpMethod.POST);


		httpRequest.setUrl(paypalProviderCreateOrderUrl);
		httpRequest.setHeaders(headers);
		httpRequest.setBody(requestAsJson);

		log.info("Prepared HttpRequest for PP Create Order: {}", httpRequest);
		return httpRequest;

	}
	/* *
	 * only success response is returned back.
	 * Else we throw exception with valid errorCode & errorMessage
	 */

	public PPOrderResponse processResponse(ResponseEntity<String> httpResponse) {
		log.info("Processing response from PayPal Provider Create Order response..|| httpResponse: {}",
				httpResponse);

		if (httpResponse.getStatusCode().equals(HttpStatus.OK)) {  //OK = 200
			log.info("PayPal Provider Create Order successful. Response Body: {}",
					httpResponse.getBody());

			PPOrderResponse responseObj = jsonUtil.fromJson(
					httpResponse.getBody(), PPOrderResponse.class);	
			
			if (responseObj != null 
					&& responseObj.getOrderId() != null 
					&& responseObj.getPaypalStatus() != null
					&& responseObj.getRedirectUrl() != null) {
				log.info("Parsed PayPal order response successfully: {}",
						responseObj);
				return responseObj;
				
			} else {
				log.warn("PPOrderResponse mapping resulted in null object.");
			
			}
			
		}
		if (httpResponse.getStatusCode().is4xxClientError() 
				|| httpResponse.getStatusCode().is5xxServerError()) {
			log.error("Received 4xx/5xx error response  from PayPal Provider service.");
			
			PPErrorResponse errorResponse = jsonUtil.fromJson(
					httpResponse.getBody(), PPErrorResponse.class);
			
			throw new ProcessingServiceException(
					errorResponse.getErrorCode(),
					errorResponse.getErrorMessage(),
					HttpStatus.valueOf(httpResponse.getStatusCode().value()));
		}
			
		
		log.error("Unexpected response from PayPal Provider service."
				+ " httpResponse: {}",httpResponse);
		throw new ProcessingServiceException(
				ErrorCodeEnum.PAYPAL_PROVIDER_UNKNOWN_ERROR.getErrorCode(),
				ErrorCodeEnum.PAYPAL_PROVIDER_UNKNOWN_ERROR.getErrorMessage(),
				HttpStatus.BAD_GATEWAY); 
		
		}



}
