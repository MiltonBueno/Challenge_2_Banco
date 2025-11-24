package com.challenge2.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.challenge2.domain.Client;

/**
 * Repository for Client persistence operations.
 */
public interface ClientRepository extends JpaRepository<Client, UUID> {
	
}
