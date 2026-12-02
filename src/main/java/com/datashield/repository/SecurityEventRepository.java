package com.datashield.repository;

import com.datashield.entity.SecurityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {

    List<SecurityEvent> findAllByOrderByCreatedAtDesc();

    long countByEventStatus(String eventStatus);

    long countByEventType(String eventType);

    long countByRuleTriggered(String ruleTriggered);
}
