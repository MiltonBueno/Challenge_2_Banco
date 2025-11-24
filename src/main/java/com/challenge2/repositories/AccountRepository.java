package com.challenge2.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.challenge2.domain.Agency;
import com.challenge2.domain.Client;
import com.challenge2.domain.account.Account;

/**
 * Repository for Account persistence operations.
 */
public interface AccountRepository extends JpaRepository<Account, String> {
	
    Optional<Account> findByAccountNumber(String accountNumber);

	void deleteByAccountNumber(String accountNumber);
    
    List<Account> findByClient(Client client);
    
    List<Account> findByAgency(Agency agency);
    
}  
