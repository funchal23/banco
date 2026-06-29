package com.lucasfunchal.contacorrente.infraestrutura.web.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferirRequest(
        @NotBlank(message = "numeroContaOrigem é obrigatório")
        String numeroContaOrigem,

        @NotBlank(message = "numeroContaDestino é obrigatório")
        String numeroContaDestino,

        @NotNull(message = "valor é obrigatório")
        @DecimalMin(value = "0.01", message = "valor deve ser maior que zero")
        BigDecimal valor
) {}
