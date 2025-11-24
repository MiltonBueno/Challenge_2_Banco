package com.challenge2.services;

import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.challenge2.domain.Client;
import com.challenge2.dto.ClientDTO;
import com.challenge2.dto.CreateClientRequestDTO;
import com.challenge2.exceptions.BusinessException;
import com.challenge2.exceptions.DomainNotFoundException;
import com.challenge2.repositories.ClientRepository;

/**
 * Service layer for managing clients
 */
@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public ClientDTO save(CreateClientRequestDTO request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            throw new BusinessException("Client name cannot be null or empty");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("Client password cannot be null or empty");
        }
        Client client = new Client(request.getName(), request.getPassword());
        clientRepository.save(client);
        return new ClientDTO(client);
    }

    public List<ClientDTO> findAll() {
    	List<Client> clients = clientRepository.findAll();
    	return clients.stream().map(x -> new ClientDTO(x)).toList();
    }

    public ClientDTO findById(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new DomainNotFoundException("Client not found for id: " + id));
        return new ClientDTO(client);
    }

    public void deleteById(UUID id) {
        if (!clientRepository.existsById(id)) {
            throw new DomainNotFoundException("Client not found for id: " + id);
        }
        
        try {
            clientRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(
                "Cannot delete client with active accounts. "
            );
        }
    }
    
    /**
     * Internal method to get Client entity by ID.
     * Used by other services and internal components like DataSeeder.
     */
    public Client getClientEntityById(UUID id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new DomainNotFoundException("Client not found for id: " + id));
    }

}

