package com.challenge2.resources;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.challenge2.dto.ClientDTO;
import com.challenge2.dto.CreateClientRequestDTO;
import com.challenge2.services.ClientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/clients")
@Tag(name = "Clients", description = "Endpoints for managing bank clients")
public class ClientResource {
	
	private ClientService service;
	
	public ClientResource(ClientService service){
		this.service = service;
	}
	
	@PostMapping
	@Operation(summary = "Create a new client", description = "Registers a new client.")
	@ApiResponse(responseCode = "201", description = "Client created successfully", content = @Content(schema = @Schema(implementation = ClientDTO.class)))
	@ApiResponse(responseCode = "400", description = "Invalid input data")
	public ResponseEntity<ClientDTO> save(@RequestBody CreateClientRequestDTO request){
		ClientDTO clientDTO = service.save(request);
		URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(clientDTO.getId()).toUri();
		return ResponseEntity.created(uri).body(clientDTO);		
	}
	
	@GetMapping
	@Operation(summary = "List all clients", description = "Retrieves a list of all registered clients.")
	@ApiResponse(responseCode = "200", description = "List of clients retrieved")
	public ResponseEntity<List<ClientDTO>> findAll(){
		List<ClientDTO> clients = service.findAll();
		return ResponseEntity.ok().body(clients);
	}
	
	@GetMapping("/{id}")
	@Operation(summary = "Find client by ID", description = "Retrieves client details by their ID.")
	@ApiResponse(responseCode = "200", description = "Client found")
	@ApiResponse(responseCode = "404", description = "Client not found")
	public ResponseEntity<ClientDTO> findById(@PathVariable UUID id){
		ClientDTO obj = service.findById(id);
		return ResponseEntity.ok().body(obj);
	}
	
	@DeleteMapping("/{id}")
	@Operation(summary = "Delete client", description = "Deletes a client by their ID. Cannot delete if they have active accounts.")
	@ApiResponse(responseCode = "204", description = "Client deleted successfully")
	@ApiResponse(responseCode = "400", description = "Client has active accounts")
	@ApiResponse(responseCode = "404", description = "Client not found")
	public ResponseEntity<Void> deleteById(@PathVariable UUID id){
		service.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}
