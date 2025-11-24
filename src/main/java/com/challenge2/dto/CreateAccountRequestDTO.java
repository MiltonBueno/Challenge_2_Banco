package com.challenge2.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.challenge2.enums.AccountType;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request DTO for creating a new Account")
public class CreateAccountRequestDTO {
	
	@Schema(description = "Account number", example = "12345-6", requiredMode = Schema.RequiredMode.REQUIRED)
	private String accountNumber;
	
	@Schema(description = "Client ID", example = "123e4567-e89b-12d3-a456-426614174000", requiredMode = Schema.RequiredMode.REQUIRED)
	private UUID clientId;
	
	@Schema(description = "Agency number", example = "001", requiredMode = Schema.RequiredMode.REQUIRED)
	private String agencyNumber;
	
	@Schema(description = "Initial balance", example = "100.00", requiredMode = Schema.RequiredMode.REQUIRED)
	private BigDecimal initialBalance;
	
	@Schema(description = "Type of account", example = "CHECKING", requiredMode = Schema.RequiredMode.REQUIRED)
	private AccountType accountType;
	
	public CreateAccountRequestDTO() {
	}
	
	public CreateAccountRequestDTO(String accountNumber, UUID clientId, String agencyNumber, 
			BigDecimal initialBalance, AccountType accountType) {
		this.accountNumber = accountNumber;
		this.clientId = clientId;
		this.agencyNumber = agencyNumber;
		this.initialBalance = initialBalance;
		this.accountType = accountType;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public UUID getClientId() {
		return clientId;
	}

	public void setClientId(UUID clientId) {
		this.clientId = clientId;
	}

	public String getAgencyNumber() {
		return agencyNumber;
	}

	public void setAgencyNumber(String agencyNumber) {
		this.agencyNumber = agencyNumber;
	}

	public BigDecimal getInitialBalance() {
		return initialBalance;
	}

	public void setInitialBalance(BigDecimal initialBalance) {
		this.initialBalance = initialBalance;
	}

	public AccountType getAccountType() {
		return accountType;
	}

	public void setAccountType(AccountType accountType) {
		this.accountType = accountType;
	}
	
}
