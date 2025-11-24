package com.challenge2.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.challenge2.domain.account.Account;
import com.challenge2.domain.transaction.Transaction;

/**
 * Repository for Transaction persistence operations.
 */
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    
	List<Transaction> findBySourceAccountOrTargetAccount(Account sourceAccount, Account targetAccount);

}
