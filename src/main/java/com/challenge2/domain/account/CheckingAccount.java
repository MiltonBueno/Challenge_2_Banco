package com.challenge2.domain.account;

import java.math.BigDecimal;

import com.challenge2.domain.Agency;
import com.challenge2.domain.Client;
import com.challenge2.enums.AccountType;
import com.challenge2.util.BankingConfig;

import jakarta.persistence.Entity;

@Entity
public class CheckingAccount extends Account {

    protected CheckingAccount() {
    }

	public CheckingAccount(String accountNumber, Client client, Agency agency, BigDecimal balance) {
		super(accountNumber, client, agency, balance, BankingConfig.DEFAULT_CHECKING_ACCOUNT_LIMIT);
	}

	@Override
	public AccountType getAccountType() {
		return AccountType.CHECKING;
	}
	
}
