package com.datashield.dto;

public class MaskResponse {

    private String dataType;
    private String maskedValue;
    private boolean maskingApplied;
    private String status;
    private Long eventId;

    public MaskResponse() {
    }

    public MaskResponse(
            String dataType,
            String maskedValue,
            boolean maskingApplied,
            String status,
            Long eventId
    ) {
        this.dataType = dataType;
        this.maskedValue = maskedValue;
        this.maskingApplied = maskingApplied;
        this.status = status;
        this.eventId = eventId;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getMaskedValue() {
        return maskedValue;
    }

    public void setMaskedValue(String maskedValue) {
        this.maskedValue = maskedValue;
    }

    public boolean isMaskingApplied() {
        return maskingApplied;
    }

    public void setMaskingApplied(boolean maskingApplied) {
        this.maskingApplied = maskingApplied;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }
}
