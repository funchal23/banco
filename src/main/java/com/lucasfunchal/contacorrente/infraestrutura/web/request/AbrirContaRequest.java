package com.lucasfunchal.contacorrente.infraestrutura.web.request;

import jakarta.validation.constraints.NotBlank;

public record AbrirContaRequest(
        @NotBlank(message = "documento é obrigatório")
        String documento
) {}
