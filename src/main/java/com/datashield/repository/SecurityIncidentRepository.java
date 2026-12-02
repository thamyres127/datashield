package com.datashield.repository;

import com.datashield.entity.SecurityIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityIncidentRepository extends JpaRepository<SecurityIncident, Long> {

    List<SecurityIncident> findAllByOrderByCreatedAtDesc();

    long countByIncidentType(String incidentType);

    long countBySeverity(String severity);

    long countByIncidentStatus(String incidentStatus);
}
