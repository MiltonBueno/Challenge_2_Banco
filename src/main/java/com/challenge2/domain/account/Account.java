package com.challenge2.domain.account;

import java.math.BigDecimal;
import java.util.Objects;

import com.challenge2.domain.Agency;
import com.challenge2.domain.Client;
import com.challenge2.enums.AccountType;
import com.challenge2.util.NumberFormatter;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name = "tb_account")
public abstract class Account{

	@Id
	private String accountNumber;
	
	@ManyToOne
	@JoinColumn(name = "client_id")
	private Client client;
	
	@ManyToOne
	@JoinColumn(name = "agency_number")
	private Agency agency;
	
    protected BigDecimal balance = BigDecimal.ZERO;
    protected BigDecimal creditLimit = BigDecimal.ZERO;

	protected Account() {
    }

	public Account(String accountNumber, Client client, Agency agency, BigDecimal balance, BigDecimal creditLimit) {
		this.accountNumber = accountNumber;
		this.client = client;
		this.agency = agency;
		this.balance = balance;
		this.creditLimit = creditLimit;
	}	
	
	public Client getClient() {
		return client;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public Agency getAgency() {
		return agency;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public BigDecimal getCreditLimit() {
		return creditLimit;
	}

	public void setCreditLimit(BigDecimal creditLimit) {
		this.creditLimit = creditLimit;
	}
	
	public void withdrawValue(BigDecimal amount) {
	    balance = balance.subtract(amount);
	}
	
	public void depositValue(BigDecimal amount) {
	    balance = balance.add(amount);
	}
	
	public void receiveTransfer(BigDecimal amount) {
	    balance = balance.add(amount);
	}
	
	public void transferValue(BigDecimal amount, Account targetAccount) {
	    balance = balance.subtract(amount);
	    targetAccount.receiveTransfer(amount);
	}
	
	/**
	 * Calculates maximum amount available for withdrawal or transfer.
	 * Default implementation: balance + creditLimit
	 */
	public BigDecimal getMaxAvailable() {
		return balance.add(creditLimit);
	}

	@Override
	public int hashCode() {
		return Objects.hash(accountNumber);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Account other = (Account) obj;
		return Objects.equals(accountNumber, other.accountNumber);
	}

	public abstract AccountType getAccountType();

	@Override
	public String toString() {
		return getAccountType() + " #" + accountNumber + 
		       " | Owner: " + client.getName() + 
		       " | Agency: " + agency.getAgencyNumber() + 
		       " | Balance: " + NumberFormatter.formatAmount(balance) + 
		       " | Limit: " + NumberFormatter.formatAmount(creditLimit);
	}
	
}
