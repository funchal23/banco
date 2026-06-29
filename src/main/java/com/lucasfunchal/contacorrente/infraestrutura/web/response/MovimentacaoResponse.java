package com.lucasfunchal.contacorrente.infraestrutura.web.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record MovimentacaoResponse(
        UUID id,
        UUID transacaoId,
        String tipo,
        BigDecimal valor,
        BigDecimal saldoApos,
        @JsonInclude(JsonInclude.Include.NON_NULL) String numeroContaRelacionada,
        Instant criadoEm,
        @JsonInclude(JsonInclude.Include.NON_NULL) Metadata metadata
) {
    public static MovimentacaoResponse from(Movimentacao movimentacao, String numeroConta) {
        return new MovimentacaoResponse(
                movimentacao.getId(), movimentacao.getTransacaoId(), movimentacao.getTipo().name(),
                movimentacao.getValor().getValor(), movimentacao.getSaldoApos().getValor(),
                movimentacao.getNumeroContaRelacionada(), movimentacao.getCriadoEm(), Metadata.from(getLink(numeroConta))
        );
    }

    public static MovimentacaoResponse from(Movimentacao movimentacao) {
        return new MovimentacaoResponse(
                movimentacao.getId(), movimentacao.getTransacaoId(), movimentacao.getTipo().name(),
                movimentacao.getValor().getValor(), movimentacao.getSaldoApos().getValor(),
                movimentacao.getNumeroContaRelacionada(), movimentacao.getCriadoEm(), null);
    }

    private static Map<String, Link> getLink(String numeroConta){
        String base = "/api/v1/contas";
        return Map.of(
                "extrato", new Link(base + "/" + numeroConta + "/extrato"),
                "depositar", new Link(base + "/" + numeroConta + "/depositos"),
                "sacar", new Link(base + "/" + numeroConta + "/saques"),
                "transferir", new Link("/api/v1/transferencias")
        );
    }
}
