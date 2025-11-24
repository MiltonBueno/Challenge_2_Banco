package com.challenge2.resources;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.challenge2.domain.account.Account;
import com.challenge2.dto.AccountDTO;
import com.challenge2.dto.CreateAccountRequestDTO;
import com.challenge2.dto.TransactionDTO;
import com.challenge2.services.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/accounts")
@Tag(name = "Accounts", description = "Endpoints for managing bank accounts")
public class AccountResource {
	
	@Schema(description = "Request object for deposit")
	record DepositRequest(@Schema(description = "Amount to deposit", example = "100.00") BigDecimal amount) {}
	
	@Schema(description = "Request object for withdrawal")
	record WithdrawRequest(@Schema(description = "Amount to withdraw", example = "50.00") BigDecimal amount) {}
	
	@Schema(description = "Request object for transfer")
	record TransferRequest(
			@Schema(description = "Target account number", example = "12345-6") String targetAccountNumber, 
			@Schema(description = "Amount to transfer", example = "200.00") BigDecimal amount) {}
	
	@Schema(description = "Request object for updating limit")
	record UpdateLimitRequest(@Schema(description = "New credit limit", example = "1000.00") BigDecimal newLimit) {}
	
	private AccountService service;
	
	public AccountResource(AccountService service) {
	    this.service = service;
	}
	
	@PostMapping
	@Operation(summary = "Create a new account", description = "Creates a new account (Business, Checking, or Savings) for an existing client and agency.")
	@ApiResponse(responseCode = "201", description = "Account created successfully", content = @Content(schema = @Schema(implementation = AccountDTO.class)))
	@ApiResponse(responseCode = "400", description = "Invalid input data")
	@ApiResponse(responseCode = "404", description = "Client or Agency not found")
	public ResponseEntity<AccountDTO> createAccount(@RequestBody CreateAccountRequestDTO request) {
	    AccountDTO accountDTO = service.createAccount(request);
	    URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{accountNumber}")
	            .buildAndExpand(accountDTO.getAccountNumber()).toUri();
	    return ResponseEntity.created(uri).body(accountDTO);
	}
	
	@GetMapping("/{accountNumber}")
	@Operation(summary = "Find account by number", description = "Retrieves account details by its account number.")
	@ApiResponse(responseCode = "200", description = "Account found")
	@ApiResponse(responseCode = "404", description = "Account not found")
	public ResponseEntity<AccountDTO> findByAccountNumber(@PathVariable String accountNumber){
		AccountDTO obj = service.findByAccountNumber(accountNumber);
		return ResponseEntity.ok().body(obj);
	}
	
	@GetMapping
	@Operation(summary = "List all accounts", description = "Retrieves a list of all registered accounts.")
	@ApiResponse(responseCode = "200", description = "List of accounts retrieved")
	public ResponseEntity<List<AccountDTO>> findAll(){
		List<AccountDTO> accounts = service.findAll();
		return ResponseEntity.ok().body(accounts);
	}
	
	@PostMapping("/{accountNumber}/deposit")
	@Operation(summary = "Perform a deposit", description = "Deposits a specific amount into the account.")
	@ApiResponse(responseCode = "200", description = "Deposit successful")
	@ApiResponse(responseCode = "400", description = "Invalid amount")
	@ApiResponse(responseCode = "404", description = "Account not found")
	public ResponseEntity<TransactionDTO> deposit(@PathVariable String accountNumber, @RequestBody DepositRequest request) {
		Account account = service.getAccountByNumber(accountNumber);
		TransactionDTO receipt = service.deposit(account, request.amount());
		return ResponseEntity.ok(receipt);
	}
	
	@PostMapping("/{accountNumber}/withdraw")
	@Operation(summary = "Perform a withdrawal", description = "Withdraws a specific amount from the account.")
	@ApiResponse(responseCode = "200", description = "Withdrawal successful")
	@ApiResponse(responseCode = "400", description = "Invalid amount")
	@ApiResponse(responseCode = "422", description = "Insufficient balance")
	@ApiResponse(responseCode = "404", description = "Account not found")
	public ResponseEntity<TransactionDTO> withdraw(@PathVariable String accountNumber, @RequestBody WithdrawRequest request) {
		Account account = service.getAccountByNumber(accountNumber);
		TransactionDTO receipt = service.withdraw(account, request.amount());
		return ResponseEntity.ok(receipt);
	}
	
	@PostMapping("/{accountNumber}/transfer")
	@Operation(summary = "Perform a transfer", description = "Transfers a specific amount to another account.")
	@ApiResponse(responseCode = "200", description = "Transfer successful")
	@ApiResponse(responseCode = "400", description = "Invalid amount or night limit exceeded")
	@ApiResponse(responseCode = "422", description = "Insufficient balance")
	@ApiResponse(responseCode = "404", description = "Source or Target account not found")
	public ResponseEntity<TransactionDTO> transfer(@PathVariable String accountNumber, 
			@RequestBody TransferRequest request) {
		Account source = service.getAccountByNumber(accountNumber);
		Account target = service.getAccountByNumber(request.targetAccountNumber());
		TransactionDTO receipt = service.transfer(source, target, request.amount());
		return ResponseEntity.ok(receipt);
	}
	
	@PutMapping("/{accountNumber}/limit")
	@Operation(summary = "Update credit limit", description = "Updates the credit limit of the account.")
	@ApiResponse(responseCode = "200", description = "Limit updated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid limit value")
	@ApiResponse(responseCode = "404", description = "Account not found")
	public ResponseEntity<AccountDTO> updateLimit(@PathVariable String accountNumber, @RequestBody UpdateLimitRequest request) {
		Account account = service.getAccountByNumber(accountNumber);
		service.updateLimit(account, request.newLimit());
		return ResponseEntity.ok(new AccountDTO(account));
	}
	
	@DeleteMapping("/{accountNumber}")
	@Operation(summary = "Delete account", description = "Deletes an account by its number. Cannot delete if there are existing transactions.")
	@ApiResponse(responseCode = "204", description = "Account deleted successfully")
	@ApiResponse(responseCode = "400", description = "Account has existing transactions")
	@ApiResponse(responseCode = "404", description = "Account not found")
	public ResponseEntity<Void> deleteByAccountNumber(@PathVariable String accountNumber) {
		service.deleteByAccountNumber(accountNumber);
		return ResponseEntity.noContent().build();
	}

}
