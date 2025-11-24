package com.challenge2.domain.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import com.challenge2.domain.BaseIdEntity;
import com.challenge2.domain.account.Account;
import com.challenge2.exceptions.InvalidInputException;
import com.challenge2.util.NumberFormatter;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_transaction")
public class Transaction extends BaseIdEntity {
	
	private LocalDateTime transactionTime = LocalDateTime.now();
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
	private TransactionType type;
	
	@ManyToOne
	@JoinColumn(name = "source_account_number")
    private Account sourceAccount;
    
	@ManyToOne
	@JoinColumn(name = "target_account_number")
	private Account targetAccount;

    protected Transaction() {
    }

	/**
	 * Constructor for TRANSFERENCE transactions.
	 * For DEPOSIT and WITHDRAW, use the single-account constructor.
	 */
	public Transaction(BigDecimal amount, TransactionType type, Account sourceAccount, Account targetAccount) {
		this.amount = amount;
		this.type = type;
		this.sourceAccount = sourceAccount;
		this.targetAccount = targetAccount;
	}
	
	/**
	 * Constructor for DEPOSIT and WITHDRAW transactions.
	 * Automatically assigns sourceAccount or targetAccount based on type.
	 * 
	 * @param amount the transaction amount
	 * @param type DEPOSIT or WITHDRAW only
	 * @param account the account involved
	 * @throws InvalidInputException if type is TRANSFERENCE
	 */
	public Transaction(BigDecimal amount, TransactionType type, Account account) {
		this.amount = amount;
		this.type = type;
		if(type == TransactionType.DEPOSIT) {
			this.targetAccount = account;
			this.sourceAccount = null;
		} else if(type == TransactionType.WITHDRAW) {
			this.sourceAccount = account;
			this.targetAccount = null;
		} else {
			throw new InvalidInputException("The transaction type is invalid");
		}
	}

	public UUID getId() {
		return id;
	}
	
	public LocalDateTime getTransactionTime() {
		return transactionTime;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public TransactionType getType() {
		return type;
	}

	public Account getSourceAccount() {
		return sourceAccount;
	}

	public Account getTargetAccount() {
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
		Transaction other = (Transaction) obj;
		return Objects.equals(id, other.id);
	}

	@Override
	public String toString() {
		String sourceAccountNumber = (sourceAccount != null) ? sourceAccount.getAccountNumber() : "N/A";
		String targetAccountNumber = (targetAccount != null) ? targetAccount.getAccountNumber() : "N/A";
		return "Transaction [id=" + id + ", transactionTime=" + NumberFormatter.formatDateTime(transactionTime) + ", amount=" + NumberFormatter.formatAmount(amount) + ", type=" + type
				+ ", sourceAccount=" + sourceAccountNumber + ", targetAccount=" + targetAccountNumber + "]";
	}
	
}
