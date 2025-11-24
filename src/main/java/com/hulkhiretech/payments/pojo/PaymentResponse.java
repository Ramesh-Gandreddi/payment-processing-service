package com.hulkhiretech.payments.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)  //dont give null values in json
public class PaymentResponse {

	private String txnReference;
	private int txnStatusId;
	
	private String redirectUrl;
	private String providerReference;  // orderid from create order
	
	
}
