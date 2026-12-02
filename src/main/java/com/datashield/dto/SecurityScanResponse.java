package com.datashield.dto;

public class SecurityScanResponse {

    private boolean suspicious;
    private String incidentType;
    private String severity;
    private String status;
    private String message;
    private Long eventId;

    public SecurityScanResponse() {
    }

    public SecurityScanResponse(
            boolean suspicious,
            String incidentType,
            String severity,
            String status,
            String message,
            Long eventId
    ) {
        this.suspicious = suspicious;
        this.incidentType = incidentType;
        this.severity = severity;
        this.status = status;
        this.message = message;
        this.eventId = eventId;
    }

    public boolean isSuspicious() {
        return suspicious;
    }

    public void setSuspicious(boolean suspicious) {
        this.suspicious = suspicious;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public void setIncidentType(String incidentType) {
        this.incidentType = incidentType;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }
}
