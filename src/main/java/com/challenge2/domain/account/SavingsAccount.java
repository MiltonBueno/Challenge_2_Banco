package com.challenge2.domain.account;

import java.math.BigDecimal;

import com.challenge2.domain.Agency;
import com.challenge2.domain.Client;
import com.challenge2.enums.AccountType;
import com.challenge2.util.BankingConfig;

import jakarta.persistence.Entity;

/**
 * Savings account with possibility of 0.5% interest rate.
 * Default initial limit of 0
 */
@Entity
public class SavingsAccount extends Account {

    protected SavingsAccount() {
    }

	public SavingsAccount(String accountNumber, Client client, Agency agency, BigDecimal balance) {
		super(accountNumber, client, agency, balance, BankingConfig.DEFAULT_SAVINGS_ACCOUNT_LIMIT);
	}
	
	public void applyInterest() {    
		BigDecimal interestRate = BankingConfig.SAVINGS_ACCOUNT_INTEREST_RATE;
		BigDecimal interest = balance.multiply(interestRate);
		balance = balance.add(interest);
	}

	@Override
	public AccountType getAccountType() {
		return AccountType.SAVINGS;
	}

}
