package com.challenge2.domain.account;

import java.math.BigDecimal;

import com.challenge2.domain.Agency;
import com.challenge2.domain.Client;
import com.challenge2.enums.AccountType;
import com.challenge2.util.BankingConfig;

import jakarta.persistence.Entity;

/**
 * Business account with 0.75% transaction fee on all operations.
 * Fee is added to withdrawals/transfers and deducted from deposits.
 */
@Entity
public class BusinessAccount extends Account{
	
    protected BusinessAccount() {
    }

	public BusinessAccount(String accountNumber, Client client, Agency agency, BigDecimal balance) {
		super(accountNumber, client, agency, balance, BankingConfig.DEFAULT_BUSINESS_ACCOUNT_LIMIT);
	}

	@Override
	public void withdrawValue(BigDecimal amount) {
		BigDecimal fee = calculateFee(amount);
	    balance = balance.subtract(amount.add(fee));
	}

	@Override
	public void depositValue(BigDecimal amount) {
		BigDecimal fee = calculateFee(amount);
	    balance = balance.add(amount.subtract(fee));
	}

	@Override
	public void transferValue(BigDecimal amount, Account targetAccount) {
		BigDecimal fee = calculateFee(amount);
	    balance = balance.subtract(amount.add(fee));
	    targetAccount.receiveTransfer(amount);
	}
	
	private BigDecimal calculateFee(BigDecimal amount) {
		BigDecimal percentualFee = BankingConfig.BUSINESS_ACCOUNT_PERCENTUAL_FEE;
		BigDecimal fee = amount.multiply(percentualFee);
		return fee;
	}

	@Override
	public BigDecimal getMaxAvailable() {
		BigDecimal totalAvailable = balance.add(creditLimit);
		BigDecimal feeMultiplier = BigDecimal.ONE.add(BankingConfig.BUSINESS_ACCOUNT_PERCENTUAL_FEE);
		return totalAvailable.divide(feeMultiplier, 2, java.math.RoundingMode.DOWN);
	}

	@Override
	public AccountType getAccountType() {
		return AccountType.BUSINESS;
	}

}
