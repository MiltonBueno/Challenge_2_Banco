package com.challenge2.services;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.challenge2.domain.Agency;
import com.challenge2.domain.Client;
import com.challenge2.domain.account.Account;
import com.challenge2.domain.account.BusinessAccount;
import com.challenge2.domain.account.CheckingAccount;
import com.challenge2.domain.account.SavingsAccount;
import com.challenge2.dto.AccountDTO;
import com.challenge2.dto.CreateAccountRequestDTO;
import com.challenge2.dto.TransactionDTO;
import com.challenge2.enums.AccountType;
import com.challenge2.exceptions.BusinessException;
import com.challenge2.exceptions.DomainNotFoundException;
import com.challenge2.exceptions.InsufficientBalanceException;
import com.challenge2.repositories.AccountRepository;
import com.challenge2.util.BankingConfig;
import com.challenge2.util.NumberFormatter;

/**
 * Service layer for managing bank account operations.
 * Manages business logic for deposits, withdrawals, transfers
 * and account creation with validation of business rules.
 */
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    private final ClientService clientService;
    private final AgencyService agencyService;

    public AccountService(AccountRepository accountRepository, TransactionService transactionService, 
    		ClientService clientService, AgencyService agencyService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
        this.clientService = clientService;
        this.agencyService = agencyService;
    }
    
    public AccountDTO createAccount(CreateAccountRequestDTO request) {
    	
        Client client = clientService.getClientEntityById(request.getClientId());
        Agency agency = agencyService.getAgencyEntityByNumber(request.getAgencyNumber());
              
        return switch(request.getAccountType()) {
            case AccountType.BUSINESS -> createBusinessAccount(request.getAccountNumber(), client, agency, request.getInitialBalance());
            case AccountType.CHECKING -> createCheckingAccount(request.getAccountNumber(), client, agency, request.getInitialBalance());
            case AccountType.SAVINGS -> createSavingsAccount(request.getAccountNumber(), client, agency, request.getInitialBalance());
            default -> throw new BusinessException("Invalid account type");
        };
        
    }
    
    public AccountDTO createBusinessAccount(String accountNumber, Client client, Agency agency, BigDecimal initialBalance) {
    	Account newBusinessAccount = new BusinessAccount(accountNumber, client, agency, initialBalance);
    	save(newBusinessAccount);
    	return new AccountDTO(newBusinessAccount);
    }
    
    public AccountDTO createCheckingAccount(String accountNumber, Client client, Agency agency, BigDecimal initialBalance) {
    	Account newCheckingAccount = new CheckingAccount(accountNumber, client, agency, initialBalance);
    	save(newCheckingAccount);
    	return new AccountDTO(newCheckingAccount);
    }
    
    public AccountDTO createSavingsAccount(String accountNumber, Client client, Agency agency, BigDecimal initialBalance) {
    	Account newSavingsAccount = new SavingsAccount(accountNumber, client, agency, initialBalance);
    	save(newSavingsAccount);
    	return new AccountDTO(newSavingsAccount);
    }

    public AccountDTO findByAccountNumber(String number) {
        Account account = accountRepository.findByAccountNumber(number)
                .orElseThrow(() -> new DomainNotFoundException("Account not found for number: " + number));
        return new AccountDTO(account);
    }

    public List<AccountDTO> findAll() {
    	List<Account> accounts = accountRepository.findAll();
    	return accounts.stream().map(x -> new AccountDTO(x)).toList();
    }

    /**
     * Transfers money between accounts with validation of night limit (R$ 1,000 between 20:00-06:00)
     * and sufficient balance. Currency format is determined by the global locale configuration.
     * 
     * @param source the source account
     * @param target the target account
     * @param amount the amount to transfer
     * @return TransactionDTO with transfer receipt
     * @throws BusinessException if amount is invalid or night limit exceeded
     * @throws InsufficientBalanceException if balance is insufficient
     * @see BusinessAccount for fee information
     */
    @Transactional
    public TransactionDTO transfer(Account source, Account target, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transfer amount must be positive");
        }

        if (LocalTime.now().isAfter(BankingConfig.NIGHT_START) || LocalTime.now().isBefore(BankingConfig.NIGHT_END)) {
            if (amount.compareTo(BankingConfig.NIGHT_TRANSFER_LIMIT) > 0) {
                throw new BusinessException("Transfers above " +
                        NumberFormatter.formatAmount(BankingConfig.NIGHT_TRANSFER_LIMIT) +
                        " are not allowed between " +
                        NumberFormatter.formatTime(BankingConfig.NIGHT_START) +
                        " and " +
                        NumberFormatter.formatTime(BankingConfig.NIGHT_END) + ".");
            }
        }

        BigDecimal maxAvailable = source.getMaxAvailable();
        
        if (maxAvailable.compareTo(amount) < 0) {
            String errorMsg = String.format(
                "Insufficient balance for transfer.\n" +
                "Current balance: %s\n" +
                "Credit limit: %s\n" +
                "Maximum available to transfer: %s",
                NumberFormatter.formatAmount(source.getBalance()),
                NumberFormatter.formatAmount(source.getCreditLimit()),
                NumberFormatter.formatAmount(maxAvailable)
            );
            throw new InsufficientBalanceException(errorMsg);
        }

        source.transferValue(amount, target);
        save(source);
        save(target);

        return transactionService.registerTransfer(amount, source, target);
    }
    
    /**
     * Deposits money into an account.
     * 
     * @param targetAccount the account to receive the deposit
     * @param amount the amount to deposit
     * @return TransactionDTO with deposit receipt
     * @throws BusinessException if amount is invalid
     * @see BusinessAccount for fee information
     */
    @Transactional
    public TransactionDTO deposit(Account targetAccount, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Deposit amount must be positive");
        }

        targetAccount.depositValue(amount);
        save(targetAccount);

        return transactionService.registerDeposit(amount, targetAccount);
    }

    /**
     * Withdraws money from an account with balance and limit validation.
     * Currency format is determined by the global locale configuration.
     * 
     * @param sourceAccount the account to withdraw from
     * @param amount the amount to withdraw
     * @return TransactionDTO with withdrawal receipt
     * @throws BusinessException if amount is invalid
     * @throws InsufficientBalanceException if balance is insufficient
     * @see BusinessAccount for fee information
     */
    @Transactional
    public TransactionDTO withdraw(Account sourceAccount, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Withdrawal amount must be positive");
        }

        BigDecimal maxAvailable = sourceAccount.getMaxAvailable();
        
        if (maxAvailable.compareTo(amount) < 0) {
            String errorMsg = String.format(
                "Insufficient balance for withdrawal.\n" +
                "Current balance: %s\n" +
                "Credit limit: %s\n" +
                "Maximum available to withdraw: %s",
                NumberFormatter.formatAmount(sourceAccount.getBalance()),
                NumberFormatter.formatAmount(sourceAccount.getCreditLimit()),
                NumberFormatter.formatAmount(maxAvailable)
            );
            throw new InsufficientBalanceException(errorMsg);
        }

        sourceAccount.withdrawValue(amount);
        save(sourceAccount);

        return transactionService.registerWithdraw(amount, sourceAccount);
    }

    public void updateLimit(Account account, BigDecimal newLimit) {
        if (newLimit == null || newLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Limit must be zero or positive");
        }

        account.setCreditLimit(newLimit);
        save(account);
    }
    
    public void deleteByAccountNumber(String accountNumber) {
        Account account = getAccountByNumber(accountNumber);
        List<TransactionDTO> transactions = transactionService.findByAccount(account);
        if (!transactions.isEmpty()) {
            throw new BusinessException(
                "Cannot delete account with existing transactions. " +
                "Account has " + transactions.size() + " transaction(s)."
            );
        }
        accountRepository.delete(account);
    }
    
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new DomainNotFoundException("Account not found for number: " + accountNumber));
    }

    private void save(Account account) {
        if (account == null || account.getAccountNumber() == null) {
            throw new BusinessException("Invalid account data");
        }
        accountRepository.save(account);
    }
    
}