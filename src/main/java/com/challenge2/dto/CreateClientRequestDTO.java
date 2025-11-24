package com.challenge2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request DTO for creating a new Client")
public class CreateClientRequestDTO {
	
	@Schema(description = "Client name", example = "João Pedro", requiredMode = Schema.RequiredMode.REQUIRED)
	private String name;
	
	@Schema(description = "Client password", example = "secret123", requiredMode = Schema.RequiredMode.REQUIRED)
	private String password;
	
	public CreateClientRequestDTO() {
	}
	
	public CreateClientRequestDTO(String name, String password) {
		this.name = name;
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
	
}
