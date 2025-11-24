package com.challenge2.dto;

import java.math.BigDecimal;
import java.util.Objects;

import com.challenge2.domain.account.Account;
import com.challenge2.enums.AccountType;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data Transfer Object representing an Account")
public class AccountDTO {

	@Schema(description = "Unique account number", example = "12345-6")
	private final String accountNumber;
	
	@Schema(description = "Client associated with the account")
	private final ClientDTO clientDTO;
	
	@Schema(description = "Agency associated with the account")
	private final AgencyDTO agencyDTO;
	
	@Schema(description = "Current balance of the account", example = "1500.00")
	private final BigDecimal balance;
	
	@Schema(description = "Credit limit available for the account", example = "500.00")
	private final BigDecimal creditLimit;
	
	@Schema(description = "Type of the account", example = "CHECKING")
	private final AccountType accountType;

	public AccountDTO(Account account) {
		this.accountNumber = account.getAccountNumber();
		this.clientDTO = new ClientDTO(account.getClient());
		this.agencyDTO = new AgencyDTO(account.getAgency());
		this.balance = account.getBalance();
		this.creditLimit = account.getCreditLimit();
		this.accountType = account.getAccountType();
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public ClientDTO getClientDTO() {
		return clientDTO;
	}

	public AgencyDTO getAgencyDTO() {
		return agencyDTO;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public BigDecimal getCreditLimit() {
		return creditLimit;
	}

	public AccountType getAccountType() {
		return accountType;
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
		AccountDTO other = (AccountDTO) obj;
		return Objects.equals(accountNumber, other.accountNumber);
	}

	@Override
	public String toString() {
		return accountType + "ACCOUNT #" + accountNumber + 
		       " | Client: " + clientDTO.getName() + 
		       " | Agency: " + agencyDTO.getAgencyNumber() + 
		       " | Balance: " + balance + 
		       " | Limit: " + creditLimit;
	}
}
