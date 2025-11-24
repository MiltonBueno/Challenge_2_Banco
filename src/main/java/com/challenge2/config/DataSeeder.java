package com.challenge2.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.challenge2.domain.account.Account;
import com.challenge2.dto.CreateAgencyRequestDTO;
import com.challenge2.dto.CreateClientRequestDTO;
import com.challenge2.services.AccountService;
import com.challenge2.services.AgencyService;
import com.challenge2.services.ClientService;

/**
 * Populates system with sample data: 2 agencies, 2 clients, 2 accounts, and 3 initial transactions.
 */
@Component
public class DataSeeder implements CommandLineRunner {
	
    private final AgencyService agencyService;
    private final ClientService clientService;
	private final AccountService accountService;

	public DataSeeder(AgencyService agencyService, ClientService clientService, AccountService accountService) {
		this.agencyService = agencyService;
		this.clientService = clientService;
		this.accountService = accountService;
	}

	@Override
	public void run(String... args) throws Exception {
		seed();
	}
	
    public void seed() {
        agencyService.save(new CreateAgencyRequestDTO("001"));
        agencyService.save(new CreateAgencyRequestDTO("002"));

        var client1DTO = clientService.save(new CreateClientRequestDTO("Alice", "123"));
        var client2DTO = clientService.save(new CreateClientRequestDTO("Bob", "123"));

        var client1 = clientService.getClientEntityById(client1DTO.getId());
        var client2 = clientService.getClientEntityById(client2DTO.getId());
        var agency1 = agencyService.getAgencyEntityByNumber("001");
        var agency2 = agencyService.getAgencyEntityByNumber("002");

        accountService.createCheckingAccount("0001", client1, agency1, new BigDecimal("1000"));
        accountService.createBusinessAccount("0002", client2, agency2, new BigDecimal("5000"));
        
        Account acc1 = accountService.getAccountByNumber("0001");
        Account acc2 = accountService.getAccountByNumber("0002");
        
        accountService.deposit(acc1, new BigDecimal("500"));
        accountService.withdraw(acc1, new BigDecimal("200"));
        accountService.transfer(acc1, acc2, new BigDecimal("150"));
    }
}

