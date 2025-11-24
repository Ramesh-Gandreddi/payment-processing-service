package com.hulkhiretech.payments.dao.interfaces.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.dao.interfaces.TransactionDao;
import com.hulkhiretech.payments.exception.ProcessingServiceException;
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

		KeyHolder keyHolder = new GeneratedKeyHolder(); // it helps returns pk auto_increment id

		jdbcTemplate.update(sql, params, keyHolder, new String[]{"id"});

		// Set the generated ID back to the object
		Number generatedId = keyHolder.getKey();
		if (generatedId != null) {
			txnEntity.setId(generatedId.intValue());
		}

		log.info("Created transaction with ID: {}", txnEntity.getId());
		return txnEntity;
	}

	@Override
	public TransactionEntity getTransactionByTxnReference(String txnReference) {
		String sql = "SELECT * FROM payments.`Transaction` WHERE txnReference = :txnReference";

		Map<String, Object> params = new HashMap<>();
		params.put("txnReference", txnReference);

		TransactionEntity txnEntity = jdbcTemplate.queryForObject(
				sql,
				params,
				new BeanPropertyRowMapper<>(TransactionEntity.class)
				);

		log.info("Fetched TransactionEntity by txnReference {}: {}", txnReference, txnEntity);
		return txnEntity;

	}

	@Override
	public void updateTransaction(TransactionEntity transaction) {
		String sql = "UPDATE payments.`Transaction` " +
				"SET txnStatusId = :txnStatusId, " +
				"providerReference = :providerReference " +
				"WHERE id = :id";

		Map<String, Object> params = new HashMap<>();
				params.put("txnStatusId", transaction.getTxnStatusId());
				params.put("providerReference", transaction.getProviderReference());
				params.put("id", transaction.getId());

		int rowsAffected = jdbcTemplate.update(sql, params);
		log.info("Updated TransactionEntity with ID {}: Rows affected: {}", transaction.getId(), rowsAffected);

		if (rowsAffected == 0) {		
			throw new ProcessingServiceException(
					ErrorCodeEnum.ERROR_UPDATTING_TRANSACTION.getErrorCode(),
					ErrorCodeEnum.ERROR_UPDATTING_TRANSACTION.getErrorMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}
}
