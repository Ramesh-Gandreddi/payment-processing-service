package com.hulkhiretech.payments.dao.interfaces.impl;

import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.hulkhiretech.payments.dao.interfaces.TransactionDao;
import com.hulkhiretech.payments.service.entity.TransactionEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
@RequiredArgsConstructor
public class TransactionDaoImpl implements TransactionDao {

	private final NamedParameterJdbcTemplate jdbcTemplate;
	
	@Override
	public TransactionEntity createTransaction(TransactionEntity txnEntity) {
		log.info("Creating TransactionEntity in DB : {}", txnEntity);
		
		
		 String sql = "INSERT INTO payments.`Transaction` (" +
	                "userId, paymentMethodId, providerId, paymentTypeId, txnStatusId, " +
	                "amount, currency, merchantTransactionReference, txnReference, providerReference, " +
	                "errorCode, errorMessage, retryCount" +
	                ") VALUES (" +
	                ":userId, :paymentMethodId, :providerId, :paymentTypeId, :txnStatusId, " +
	                ":amount, :currency, :merchantTransactionReference, :txnReference, :providerReference, " +
	                ":errorCode, :errorMessage, :retryCount" +
	                ")";

		 
		 	SqlParameterSource params =  new BeanPropertySqlParameterSource(txnEntity);

	        KeyHolder keyHolder = new GeneratedKeyHolder();

	        jdbcTemplate.update(sql, params, keyHolder, new String[]{"id"});

	        // Set the generated ID back to the object
	        Number generatedId = keyHolder.getKey();
	        if (generatedId != null) {
	            txnEntity.setId(generatedId.intValue());
	        }
	        
	        log.info("Created transaction with ID: {}", txnEntity.getId());
	        return txnEntity;
	}
}
