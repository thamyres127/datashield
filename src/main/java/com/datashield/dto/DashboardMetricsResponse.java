package com.datashield.dto;

public class DashboardMetricsResponse {

    private long totalEvents;
    private long totalIncidents;
    private long cleanOrMasked;
    private long invalidCpfBlocked;
    private long attacksQuarantined;
    private long cpfFakeBlocked;
    private long sensitiveDataMasked;
    private long injectionDetected;

    public DashboardMetricsResponse() {
    }

    public DashboardMetricsResponse(
            long totalEvents,
            long totalIncidents,
            long cleanOrMasked,
            long invalidCpfBlocked,
            long attacksQuarantined,
            long cpfFakeBlocked,
            long sensitiveDataMasked,
            long injectionDetected
    ) {
        this.totalEvents = totalEvents;
        this.totalIncidents = totalIncidents;
        this.cleanOrMasked = cleanOrMasked;
        this.invalidCpfBlocked = invalidCpfBlocked;
        this.attacksQuarantined = attacksQuarantined;
        this.cpfFakeBlocked = cpfFakeBlocked;
        this.sensitiveDataMasked = sensitiveDataMasked;
        this.injectionDetected = injectionDetected;
    }

    public long getTotalEvents() {
        return totalEvents;
    }

    public void setTotalEvents(long totalEvents) {
        this.totalEvents = totalEvents;
    }

    public long getTotalIncidents() {
        return totalIncidents;
    }

    public void setTotalIncidents(long totalIncidents) {
        this.totalIncidents = totalIncidents;
    }

    public long getCleanOrMasked() {
        return cleanOrMasked;
    }

    public void setCleanOrMasked(long cleanOrMasked) {
        this.cleanOrMasked = cleanOrMasked;
    }

    public long getInvalidCpfBlocked() {
        return invalidCpfBlocked;
    }

    public void setInvalidCpfBlocked(long invalidCpfBlocked) {
        this.invalidCpfBlocked = invalidCpfBlocked;
    }

    public long getAttacksQuarantined() {
        return attacksQuarantined;
    }

    public void setAttacksQuarantined(long attacksQuarantined) {
        this.attacksQuarantined = attacksQuarantined;
    }

    public long getCpfFakeBlocked() {
        return cpfFakeBlocked;
    }

    public void setCpfFakeBlocked(long cpfFakeBlocked) {
        this.cpfFakeBlocked = cpfFakeBlocked;
    }

    public long getSensitiveDataMasked() {
        return sensitiveDataMasked;
    }

    public void setSensitiveDataMasked(long sensitiveDataMasked) {
        this.sensitiveDataMasked = sensitiveDataMasked;
    }

    public long getInjectionDetected() {
        return injectionDetected;
    }

    public void setInjectionDetected(long injectionDetected) {
        this.injectionDetected = injectionDetected;
    }
}
