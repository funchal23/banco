package com.lucasfunchal.contacorrente.infraestrutura.web.response;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record ContaResponse(
        String numeroConta,
        String documento,
        String tipoDocumento,
        BigDecimal saldo,
        String status,
        Instant criadoEm,
        Metadata metadata
) {
    public static ContaResponse from(Conta conta) {
        return new ContaResponse(
                conta.getNumeroConta().formatted(),
                conta.getDocumento().getNumero(),
                conta.getDocumento().getTipo().name(),
                conta.getSaldo().getValor(),
                conta.getStatus().name(),
                conta.getCriadoEm(),
                Metadata.from(getLink(conta.getNumeroConta().formatted()))
        );
    }

    private static Map<String, Link> getLink(String numeroConta) {
        String base = "/api/v1/contas";
        return Map.of(
                "depositar", new Link(base + "/" + numeroConta + "/depositos"),
                "sacar", new Link(base + "/" + numeroConta + "/saques"),
                "extrato", new Link(base + "/" + numeroConta + "/extrato"),
                "transferir", new Link("/api/v1/transferencias")
        );
    }
}
