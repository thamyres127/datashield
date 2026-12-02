package com.datashield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MaskRequest {

    @NotBlank(message = "O tipo de dado é obrigatório.")
    private String dataType;

    @NotBlank(message = "O valor é obrigatório.")
    @Size(max = 1000, message = "O valor deve ter no máximo 1000 caracteres.")
    private String value;

    public MaskRequest() {
    }

    public MaskRequest(String dataType, String value) {
        this.dataType = dataType;
        this.value = value;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
