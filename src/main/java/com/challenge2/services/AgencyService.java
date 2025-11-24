package com.challenge2.services;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.challenge2.domain.Agency;
import com.challenge2.dto.AgencyDTO;
import com.challenge2.dto.CreateAgencyRequestDTO;
import com.challenge2.exceptions.BusinessException;
import com.challenge2.exceptions.DomainNotFoundException;
import com.challenge2.repositories.AgencyRepository;

/**
 * Service layer for managing agencies
 */
@Service
public class AgencyService {

    private final AgencyRepository agencyRepository;

    public AgencyService(AgencyRepository agencyRepository) {
        this.agencyRepository = agencyRepository;
    }

    public AgencyDTO save(CreateAgencyRequestDTO request) {
        if (request == null || request.getAgencyNumber() == null || request.getAgencyNumber().isBlank()) {
            throw new BusinessException("Agency number cannot be null or empty");
        }
        Agency agency = new Agency(request.getAgencyNumber());
        agencyRepository.save(agency);
        return new AgencyDTO(agency);
    }

    public List<AgencyDTO> findAll() {
    	List<Agency> agencies = agencyRepository.findAll();
    	return agencies.stream().map(x -> new AgencyDTO(x)).toList();
    }

    public AgencyDTO findByAgencyNumber(String agencyNumber) {
        Agency agency = agencyRepository.findByAgencyNumber(agencyNumber)
                .orElseThrow(() -> new DomainNotFoundException("Agency not found for number: " + agencyNumber));
        return new AgencyDTO(agency);
    }

    public void deleteByAgencyNumber(String agencyNumber) {
    	if (!agencyRepository.existsById(agencyNumber)) {
            throw new DomainNotFoundException("Agency not found for number: " + agencyNumber);
        }
        
        try {
            agencyRepository.deleteByAgencyNumber(agencyNumber);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(
                "Cannot delete agency with active accounts. "
            );
        }
    }
    
    /**
     * Internal method to get Agency entity by number.
     * Used by other services and internal components like DataSeeder.
     */
    public Agency getAgencyEntityByNumber(String agencyNumber) {
        return agencyRepository.findByAgencyNumber(agencyNumber)
            .orElseThrow(() -> new DomainNotFoundException("Agency not found for number: " + agencyNumber));
    }
    
}
