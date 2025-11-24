package com.challenge2.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import com.challenge2.domain.transaction.Transaction;
import com.challenge2.domain.transaction.TransactionType;
import com.challenge2.util.NumberFormatter;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data Transfer Object representing a Transaction")
public class TransactionDTO {
	
	@Schema(description = "Unique identifier of the transaction", example = "123e4567-e89b-12d3-a456-426614174000")
	private final UUID id;
	
	@Schema(description = "Type of the transaction", example = "DEPOSIT")
	private final TransactionType type;
	
	@Schema(description = "Amount of the transaction", example = "100.00")
	private final BigDecimal amount;
	
	@Schema(description = "Timestamp of the transaction")
	private final LocalDateTime transactionTime;
	
	@Schema(description = "Source account of the transaction (if applicable)")
	private final AccountDTO sourceAccount;
	
	@Schema(description = "Target account of the transaction (if applicable)")
	private final AccountDTO targetAccount;

	public TransactionDTO(Transaction transaction) {
		this.id = transaction.getId();
		this.type = transaction.getType();
		this.amount = transaction.getAmount();
		this.transactionTime = transaction.getTransactionTime();
		this.sourceAccount = (transaction.getSourceAccount() != null) ? new AccountDTO(transaction.getSourceAccount()) : null;
		this.targetAccount = (transaction.getTargetAccount() != null) ? new AccountDTO(transaction.getTargetAccount()) : null;
	}

	public UUID getId() {
		return id;
	}

	public TransactionType getType() {
		return type;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public LocalDateTime getTransactionTime() {
		return transactionTime;
	}

	public AccountDTO getSourceAccount() {
		return sourceAccount;
	}

	public AccountDTO getTargetAccount() {
		return targetAccount;
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TransactionDTO other = (TransactionDTO) obj;
		return Objects.equals(id, other.id);
	}

	@Override
	public String toString() {
		String sourceInfo = (sourceAccount != null) ? sourceAccount.getAccountNumber() : "N/A";
		String targetInfo = (targetAccount != null) ? targetAccount.getAccountNumber() : "N/A";
		return type + " | Amount: " + NumberFormatter.formatAmount(amount) + " | From: " + sourceInfo + " | To: " + targetInfo + " | Time: " + NumberFormatter.formatDateTime(transactionTime);
	}
	
}