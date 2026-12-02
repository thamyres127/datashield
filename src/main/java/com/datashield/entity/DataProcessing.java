package com.datashield.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "data_processing")
public class DataProcessing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false, length = 50)
    private String dataType;

    @Column(nullable = false, length = 1000)
    private String originalValue;

    @Column(nullable = false, length = 1000)
    private String processedValue;

    @Column(nullable = false)
    private Boolean maskingApplied;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public DataProcessing() {
    }

    public DataProcessing(
            Long eventId,
            String dataType,
            String originalValue,
            String processedValue,
            Boolean maskingApplied
    ) {
        this.eventId = eventId;
        this.dataType = dataType;
        this.originalValue = originalValue;
        this.processedValue = processedValue;
        this.maskingApplied = maskingApplied;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getOriginalValue() {
        return originalValue;
    }

    public void setOriginalValue(String originalValue) {
        this.originalValue = originalValue;
    }

    public String getProcessedValue() {
        return processedValue;
    }

    public void setProcessedValue(String processedValue) {
        this.processedValue = processedValue;
    }

    public Boolean getMaskingApplied() {
        return maskingApplied;
    }

    public void setMaskingApplied(Boolean maskingApplied) {
        this.maskingApplied = maskingApplied;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
