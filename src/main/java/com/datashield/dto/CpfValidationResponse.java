package com.datashield.dto;

public class CpfValidationResponse {

    private boolean valid;
    private String normalizedCpf;
    private String status;
    private String message;
    private Long eventId;

    public CpfValidationResponse() {
    }

    public CpfValidationResponse(
            boolean valid,
            String normalizedCpf,
            String status,
            String message,
            Long eventId
    ) {
        this.valid = valid;
        this.normalizedCpf = normalizedCpf;
        this.status = status;
        this.message = message;
        this.eventId = eventId;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getNormalizedCpf() {
        return normalizedCpf;
    }

    public void setNormalizedCpf(String normalizedCpf) {
        this.normalizedCpf = normalizedCpf;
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
