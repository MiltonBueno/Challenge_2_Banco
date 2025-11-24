package com.challenge2.resources;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.challenge2.domain.account.Account;
import com.challenge2.dto.TransactionDTO;
import com.challenge2.services.AccountService;
import com.challenge2.services.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transactions", description = "Endpoints for retrieving transaction history")
public class TransactionResource {
	
	private final TransactionService transactionService;
	private final AccountService accountService;

	public TransactionResource(TransactionService transactionService, AccountService accountService) {
		this.transactionService = transactionService;
		this.accountService = accountService;
	}
	
	@GetMapping
	@Operation(summary = "List all transactions", description = "Retrieves a list of all transactions in the system.")
	@ApiResponse(responseCode = "200", description = "List of transactions retrieved")
	public ResponseEntity<List<TransactionDTO>> findAll(){
		
		List<TransactionDTO> transactions = transactionService.findAll();
		return ResponseEntity.ok().body(transactions);
	}
	
	@GetMapping("/{id}")
	@Operation(summary = "Find transaction by ID", description = "Retrieves transaction details by its ID.")
	@ApiResponse(responseCode = "200", description = "Transaction found")
	@ApiResponse(responseCode = "404", description = "Transaction not found")
	public ResponseEntity<TransactionDTO> findById(@PathVariable UUID id){
		TransactionDTO obj = transactionService.findById(id);
		return ResponseEntity.ok().body(obj);
	}
	
	@DeleteMapping("/{id}")
	@Operation(summary = "Delete transaction", description = "Deletes a transaction by its ID.")
	@ApiResponse(responseCode = "204", description = "Transaction deleted successfully")
	@ApiResponse(responseCode = "404", description = "Transaction not found")
	public ResponseEntity<Void> deleteById(@PathVariable UUID id){
		transactionService.deleteById(id);
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/account/{accountNumber}")
	@Operation(summary = "Find transactions by account", description = "Retrieves all transactions involving a specific account.")
	@ApiResponse(responseCode = "200", description = "List of transactions retrieved")
	@ApiResponse(responseCode = "404", description = "Account not found")
	public ResponseEntity<List<TransactionDTO>> findByAccountNumber(@PathVariable String accountNumber) {
		Account account = accountService.getAccountByNumber(accountNumber);
	    List<TransactionDTO> transactions = transactionService.findByAccount(account);
	    return ResponseEntity.ok().body(transactions);
	}
	
}
