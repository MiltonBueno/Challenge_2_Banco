package com.challenge2.resources;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.challenge2.dto.AgencyDTO;
import com.challenge2.dto.CreateAgencyRequestDTO;
import com.challenge2.services.AgencyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/agencies")
@Tag(name = "Agencies", description = "Endpoints for managing bank agencies")
public class AgencyResource {
	
	private AgencyService service;

	public AgencyResource(AgencyService service) {
		this.service = service;
	}
	
	@PostMapping
	@Operation(summary = "Create a new agency", description = "Registers a new agency.")
	@ApiResponse(responseCode = "201", description = "Agency created successfully", content = @Content(schema = @Schema(implementation = AgencyDTO.class)))
	@ApiResponse(responseCode = "400", description = "Invalid input data")
	public ResponseEntity<AgencyDTO> save(@RequestBody CreateAgencyRequestDTO request){
		AgencyDTO agencyDTO = service.save(request);
		URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{agencyNumber}")
				.buildAndExpand(agencyDTO.getAgencyNumber()).toUri();
		return ResponseEntity.created(uri).body(agencyDTO);		
	}
	
	@GetMapping
	@Operation(summary = "List all agencies", description = "Retrieves a list of all registered agencies.")
	@ApiResponse(responseCode = "200", description = "List of agencies retrieved")
	public ResponseEntity<List<AgencyDTO>> findAll(){
		
		List<AgencyDTO> agencies = service.findAll();
		return ResponseEntity.ok().body(agencies);
	}
	
	@GetMapping("/{agencyNumber}")
	@Operation(summary = "Find agency by number", description = "Retrieves agency details by its number.")
	@ApiResponse(responseCode = "200", description = "Agency found")
	@ApiResponse(responseCode = "404", description = "Agency not found")
	public ResponseEntity<AgencyDTO> findByAgencyNumber(@PathVariable String agencyNumber){
		AgencyDTO obj = service.findByAgencyNumber(agencyNumber);
		return ResponseEntity.ok().body(obj);
	}
	
	@DeleteMapping("/{agencyNumber}")
	@Operation(summary = "Delete agency", description = "Deletes an agency by its number. Cannot delete if it has active accounts.")
	@ApiResponse(responseCode = "204", description = "Agency deleted successfully")
	@ApiResponse(responseCode = "400", description = "Agency has active accounts")
	@ApiResponse(responseCode = "404", description = "Agency not found")
	public ResponseEntity<Void> deleteByAgencyNumber(@PathVariable String agencyNumber){
		service.deleteByAgencyNumber(agencyNumber);
		return ResponseEntity.noContent().build();
	}

}
