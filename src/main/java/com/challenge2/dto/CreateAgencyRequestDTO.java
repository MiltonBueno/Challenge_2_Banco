package com.challenge2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request DTO for creating a new Agency")
public class CreateAgencyRequestDTO {
	
	@Schema(description = "Agency number", example = "001", requiredMode = Schema.RequiredMode.REQUIRED)
	private String agencyNumber;
	
	public CreateAgencyRequestDTO() {
	}
	
	public CreateAgencyRequestDTO(String agencyNumber) {
		this.agencyNumber = agencyNumber;
	}

	public String getAgencyNumber() {
		return agencyNumber;
	}

	public void setAgencyNumber(String agencyNumber) {
		this.agencyNumber = agencyNumber;
	}
	
}
