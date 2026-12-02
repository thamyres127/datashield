package com.datashield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SecurityScanRequest {

    @NotBlank(message = "O conteúdo para análise é obrigatório.")
    @Size(max = 5000, message = "O conteúdo deve ter no máximo 5000 caracteres.")
    private String input;

    public SecurityScanRequest() {
    }

    public SecurityScanRequest(String input) {
        this.input = input;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }
}
