package com.challenge2.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.challenge2.domain.account.Account;
import com.challenge2.domain.transaction.Transaction;
import com.challenge2.domain.transaction.TransactionType;
import com.challenge2.dto.TransactionDTO;
import com.challenge2.exceptions.BusinessException;
import com.challenge2.exceptions.DomainNotFoundException;
import com.challenge2.repositories.TransactionRepository;

/**
 * Service layer for managing and registering transaction operations.
 * This class don't directly alter informations of the accounts like balance,
 * its main purpose is to manage and save all the information about the transactions.
 */
@Service
public class TransactionService {

	private final TransactionRepository transactionRepository;

	public TransactionService(TransactionRepository transactionRepository) {
		this.transactionRepository = transactionRepository;
	}

	public List<TransactionDTO> findAll() {
    	List<Transaction> transactions = transactionRepository.findAll();
    	return transactions.stream().map(x -> new TransactionDTO(x)).toList();
	}

	public TransactionDTO findById(UUID id) {
		Transaction transaction = transactionRepository.findById(id)
				.orElseThrow(() -> new DomainNotFoundException("Transaction not found for id: " + id));
		return new TransactionDTO(transaction);
	}

	public void deleteById(UUID id) {
		transactionRepository.deleteById(id);
	}
	
	/**
	 * Finds all transactions where account is either source or target.
	 */
	public List<TransactionDTO> findByAccount(Account account) {
		List<Transaction> transactions = transactionRepository.findBySourceAccountOrTargetAccount(account, account);
		return transactions.stream().map(TransactionDTO::new).toList();
	}

	public TransactionDTO registerDeposit(BigDecimal amount, Account account) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException("Deposit amount must be positive");
		}
		Transaction transaction = new Transaction(amount, TransactionType.DEPOSIT, account);
		transactionRepository.save(transaction);
		return new TransactionDTO(transaction);
	}

	public TransactionDTO registerWithdraw(BigDecimal amount, Account account) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException("Withdrawal amount must be positive");
		}
		Transaction transaction = new Transaction(amount, TransactionType.WITHDRAW, account);
		transactionRepository.save(transaction);
		return new TransactionDTO(transaction);
	}

	public TransactionDTO registerTransfer(BigDecimal amount, Account source, Account target) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException("Transaction amount must be positive");
		}
		Transaction transaction = new Transaction(amount, TransactionType.TRANSFERENCE, source, target);
		transactionRepository.save(transaction);
		return new TransactionDTO(transaction);
	}

}
