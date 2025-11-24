package com.challenge2.dto;

import java.util.Objects;
import java.util.UUID;

import com.challenge2.domain.Client;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data Transfer Object representing a Client")
public class ClientDTO {
	
	@Schema(description = "Unique identifier of the client", example = "123e4567-e89b-12d3-a456-426614174000")
	private final UUID id;
	
	@Schema(description = "Name of the client", example = "João Pedro")
	private final String name;
	
	public ClientDTO(Client client) {
		this.id = client.getId();
		this.name = client.getName();
	}

	public UUID getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ClientDTO other = (ClientDTO) obj;
		return Objects.equals(id, other.id);
	}

	@Override
	public String toString() {
		return name + " (ID: " + id.toString().substring(0, 8) + "...)";
	}
}
