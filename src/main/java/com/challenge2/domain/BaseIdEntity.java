package com.challenge2.domain;

import java.util.UUID;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class BaseIdEntity {
	
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
	protected UUID id;

	public UUID getId() {
		return id;
	}

}
