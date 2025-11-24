package com.challenge2.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.challenge2.domain.Agency;

/**
 * Repository for Agency persistence operations.
 */
public interface AgencyRepository extends JpaRepository<Agency, String> {
    
    Optional<Agency> findByAgencyNumber(String agencyNumber);

	void deleteByAgencyNumber(String agencyNumber);
    
}