package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;

public interface PaymentService {

	public String createPayment(CreatePaymentRequest createPaymentRequest);
	
	public String initiatePayment(String txnReference, InitiatePaymentRequest initiatePaymentRequest);
	
	public String capturePayment(String txnReference);
}
