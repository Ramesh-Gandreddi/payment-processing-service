package com.hulkhiretech.payments.service.impl.statusprocessor;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dao.interfaces.TransactionDao;
import com.hulkhiretech.payments.service.dto.TransactionDto;
import com.hulkhiretech.payments.service.entity.TransactionEntity;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreatedStatusProcessor implements TransactionStatusProcessor {

	private final ModelMapper modelMapper;

	private final TransactionDao transactionDao;

	@Override
	public TransactionDto processStatus(TransactionDto txnDto) {
		log.info("Processing 'CREATED' status for txnDto: {}", txnDto);

		TransactionEntity txnEntity =	modelMapper.map(txnDto, TransactionEntity.class);
		log.info("Mapped TransactionEntity: {}", txnEntity);

		TransactionEntity responseEntity = transactionDao.createTransaction(txnEntity);
		log.info("Created TransactionEntity: {}", responseEntity);
		
		txnDto.setId(responseEntity.getId());
		
		log.info("Updated TransactionDto with ID: {}", txnDto);
		return txnDto;
	}

}
