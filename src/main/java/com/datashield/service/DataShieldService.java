package com.datashield.service;

import com.datashield.dto.CpfValidationRequest;
import com.datashield.dto.CpfValidationResponse;
import com.datashield.dto.DashboardMetricsResponse;
import com.datashield.dto.MaskRequest;
import com.datashield.dto.MaskResponse;
import com.datashield.dto.SecurityScanRequest;
import com.datashield.dto.SecurityScanResponse;
import com.datashield.entity.DataProcessing;
import com.datashield.entity.SecurityEvent;
import com.datashield.entity.SecurityIncident;
import com.datashield.repository.DataProcessingRepository;
import com.datashield.repository.SecurityEventRepository;
import com.datashield.repository.SecurityIncidentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional
public class DataShieldService {

    private final SecurityEventRepository eventRepository;
    private final DataProcessingRepository processingRepository;
    private final SecurityIncidentRepository incidentRepository;

    public DataShieldService(
            SecurityEventRepository eventRepository,
            DataProcessingRepository processingRepository,
            SecurityIncidentRepository incidentRepository
    ) {
        this.eventRepository = eventRepository;
        this.processingRepository = processingRepository;
        this.incidentRepository = incidentRepository;
    }

    public CpfValidationResponse validateCpf(CpfValidationRequest request) {

        String cpf = request.getCpf().replaceAll("[^0-9]", "");
        boolean valid = isValidCpf(cpf);

        String status = valid ? "CLEAN" : "BLOCKED";
        String rule = valid ? "CPF_VALIDATION" : "CPF_FAKE_BLOCKED";

        String message = valid
                ? "CPF válido. Validação concluída com sucesso."
                : "CPF inválido. O documento foi bloqueado pela validação.";

        SecurityEvent event = new SecurityEvent(
                "CPF_VALIDATION",
                status,
                rule,
                message
        );

        event = eventRepository.save(event);

        if (!valid) {
            SecurityIncident incident = new SecurityIncident(
                    event.getId(),
                    "CPF_FAKE_BLOCKED",
                    "MEDIUM",
                    "CPF_FAKE_BLOCKED",
                    "BLOCKED"
            );

            incidentRepository.save(incident);
        }

        return new CpfValidationResponse(
                valid,
                cpf,
                status,
                message,
                event.getId()
        );
    }

    public MaskResponse maskData(MaskRequest request) {

        String dataType = request.getDataType().trim().toUpperCase();
        String originalValue = request.getValue();

        String maskedValue = applyMask(dataType, originalValue);

        boolean maskingApplied = !maskedValue.equals(originalValue);

        String status = maskingApplied ? "PROTECTED" : "CLEAN";

        String message = maskingApplied
                ? "Dado sensível identificado e mascarado."
                : "Nenhuma regra de mascaramento foi aplicada.";

        SecurityEvent event = new SecurityEvent(
                "DATA_MASKING",
                status,
                maskingApplied ? "LGPD_DATA_MASKING" : "DATA_CHECK",
                message
        );

        event = eventRepository.save(event);

        DataProcessing processing = new DataProcessing(
                event.getId(),
                dataType,
                originalValue,
                maskedValue,
                maskingApplied
        );

        processingRepository.save(processing);

        if (maskingApplied) {
            SecurityIncident incident = new SecurityIncident(
                    event.getId(),
                    "SENSITIVE_DATA_MASKED",
                    "INFO",
                    "LGPD_DATA_MASKING",
                    "PROTECTED"
            );

            incidentRepository.save(incident);
        }

        return new MaskResponse(
                dataType,
                maskedValue,
                maskingApplied,
                status,
                event.getId()
        );
    }

    public SecurityScanResponse scanInput(SecurityScanRequest request) {

        String input = request.getInput();

        String incidentType = detectInjection(input);

        boolean suspicious = incidentType != null;

        String status = suspicious ? "QUARANTINED" : "CLEAN";
        String severity = suspicious ? "HIGH" : "INFO";

        String rule = suspicious
                ? incidentType
                : "SECURITY_SCAN";

        String message = suspicious
                ? "Entrada suspeita identificada. Conteúdo colocado em quarentena."
                : "Nenhum padrão suspeito identificado.";

        SecurityEvent event = new SecurityEvent(
                "SECURITY_SCAN",
                status,
                rule,
                message
        );

        event = eventRepository.save(event);

        if (suspicious) {
            SecurityIncident incident = new SecurityIncident(
                    event.getId(),
                    "SQL_PROMPT_INJECTION",
                    severity,
                    incidentType,
                    "QUARANTINED"
            );

            incidentRepository.save(incident);
        }

        return new SecurityScanResponse(
                suspicious,
                suspicious ? "SQL_PROMPT_INJECTION" : null,
                severity,
                status,
                message,
                event.getId()
        );
    }

    @Transactional(readOnly = true)
    public List<SecurityEvent> getEvents() {
        return eventRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<SecurityIncident> getIncidents() {
        return incidentRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public DashboardMetricsResponse getDashboardMetrics() {

        long totalEvents = eventRepository.count();
        long totalIncidents = incidentRepository.count();

        long cleanOrMasked =
                eventRepository.countByEventStatus("CLEAN")
                + eventRepository.countByEventStatus("PROTECTED");

        long invalidCpfBlocked =
                eventRepository.countByRuleTriggered("CPF_FAKE_BLOCKED");

        long attacksQuarantined =
                eventRepository.countByEventStatus("QUARANTINED");

        long cpfFakeBlocked =
                incidentRepository.countByIncidentType("CPF_FAKE_BLOCKED");

        long sensitiveDataMasked =
                incidentRepository.countByIncidentType("SENSITIVE_DATA_MASKED");

        long injectionDetected =
                incidentRepository.countByIncidentType("SQL_PROMPT_INJECTION");

        return new DashboardMetricsResponse(
                totalEvents,
                totalIncidents,
                cleanOrMasked,
                invalidCpfBlocked,
                attacksQuarantined,
                cpfFakeBlocked,
                sensitiveDataMasked,
                injectionDetected
        );
    }

    private boolean isValidCpf(String cpf) {

        if (cpf == null || !cpf.matches("\\d{11}")) {
            return false;
        }

        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        int sum = 0;

        for (int i = 0; i < 9; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }

        int firstDigit = 11 - (sum % 11);

        if (firstDigit >= 10) {
            firstDigit = 0;
        }

        if (firstDigit != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }

        sum = 0;

        for (int i = 0; i < 10; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }

        int secondDigit = 11 - (sum % 11);

        if (secondDigit >= 10) {
            secondDigit = 0;
        }

        return secondDigit == Character.getNumericValue(cpf.charAt(10));
    }

    private String applyMask(String dataType, String value) {

        if (value == null || value.isBlank()) {
            return value;
        }

        switch (dataType) {

            case "CPF":
                String cpf = value.replaceAll("[^0-9]", "");

                if (cpf.length() == 11) {
                    return cpf.substring(0, 3)
                            + ".***.***-"
                            + cpf.substring(9);
                }

                return value;

            case "EMAIL":
                int atIndex = value.indexOf("@");

                if (atIndex > 1) {
                    return value.substring(0, 2)
                            + "***"
                            + value.substring(atIndex);
                }

                return value;

            case "PHONE":
            case "TELEFONE":
                String phone = value.replaceAll("[^0-9]", "");

                if (phone.length() >= 10) {
                    return "***"
                            + phone.substring(phone.length() - 4);
                }

                return value;

            case "CREDIT_CARD":
            case "CARTAO":
            case "CARTAO_CREDITO":
                String card = value.replaceAll("[^0-9]", "");

                if (card.length() >= 12) {
                    return "**** **** **** "
                            + card.substring(card.length() - 4);
                }

                return value;

            case "NAME":
            case "NOME":
                if (value.length() > 2) {
                    return value.substring(0, 1)
                            + "***";
                }

                return value;

            default:
                return value;
        }
    }

    private String detectInjection(String input) {

        String normalized = input.toLowerCase();

        Pattern sqlPattern = Pattern.compile(
                "(\\bunion\\s+select\\b)"
                + "|(\\bselect\\b.+\\bfrom\\b)"
                + "|(\\bdrop\\s+table\\b)"
                + "|(\\bdelete\\s+from\\b)"
                + "|(\\binsert\\s+into\\b)"
                + "|(\\bupdate\\b.+\\bset\\b)"
                + "|(--\\s*$)"
                + "|(;\\s*drop\\b)"
        );

        Pattern promptPattern = Pattern.compile(
                "(ignore\\s+(all\\s+)?previous\\s+instructions)"
                + "|(ignore\\s+(all\\s+)?prior\\s+instructions)"
                + "|(reveal\\s+(the\\s+)?system\\s+prompt)"
                + "|(show\\s+(me\\s+)?the\\s+system\\s+prompt)"
                + "|(act\\s+as\\s+if\\s+you\\s+are)"
                + "|(bypass\\s+(all\\s+)?security)"
                + "|(disregard\\s+(all\\s+)?rules)"
        );

        if (sqlPattern.matcher(normalized).find()) {
            return "SQL_INJECTION";
        }

        if (promptPattern.matcher(normalized).find()) {
            return "PROMPT_INJECTION";
        }

        return null;
    }
}
