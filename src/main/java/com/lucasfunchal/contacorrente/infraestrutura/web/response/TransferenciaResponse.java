package com.lucasfunchal.contacorrente.infraestrutura.web.response;

import com.lucasfunchal.contacorrente.dominio.modelo.ResultadoTransferencia;

import java.util.Map;
import java.util.UUID;

public record TransferenciaResponse(
        UUID transacaoId,
        MovimentacaoResponse debito,
        MovimentacaoResponse credito,
        Metadata metadata
) {
    public static TransferenciaResponse from(ResultadoTransferencia resultado, String origem) {
        return new TransferenciaResponse(
                resultado.debito().getTransacaoId(),
                MovimentacaoResponse.from(resultado.debito()),
                MovimentacaoResponse.from(resultado.credito()),
                Metadata.from(getLink(origem))
        );
    }

    private static Map<String, Link> getLink(String origem){
        String baseContas = "/api/v1/contas";
        return Map.of("extrato", new Link(baseContas + "/" + origem + "/extrato"));
    }
}
