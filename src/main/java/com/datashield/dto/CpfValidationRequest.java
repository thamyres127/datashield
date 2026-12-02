package com.datashield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CpfValidationRequest {

    @NotBlank(message = "O CPF é obrigatório.")
    @Pattern(
            regexp = "^[0-9.\\-\\s]{11,14}$",
            message = "Informe um CPF com 11 dígitos."
    )
    private String cpf;

    public CpfValidationRequest() {
    }

    public CpfValidationRequest(String cpf) {
        this.cpf = cpf;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
