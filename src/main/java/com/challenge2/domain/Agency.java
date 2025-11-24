package com.challenge2.domain;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_agency")
public class Agency{
	
	@Id
	private String agencyNumber;
    
    protected Agency() {
    }

	public Agency(String agencyNumber) {
		this.agencyNumber = agencyNumber;
	}

	public String getAgencyNumber() {
		return agencyNumber;
	}

	@Override
	public int hashCode() {
		return Objects.hash(agencyNumber);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Agency other = (Agency) obj;
		return Objects.equals(agencyNumber, other.agencyNumber);
	}

	@Override
	public String toString() {
		return "Agency [agencyNumber=" + agencyNumber + "]";
	}
    
}
