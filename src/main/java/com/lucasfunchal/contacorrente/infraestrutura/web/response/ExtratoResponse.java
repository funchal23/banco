package com.lucasfunchal.contacorrente.infraestrutura.web.response;

import com.lucasfunchal.contacorrente.dominio.modelo.Extrato;
import jakarta.annotation.Nonnull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record ExtratoResponse(
        String numeroConta,
        BigDecimal saldoAtual,
        List<MovimentacaoResponse> movimentacoes,
        Metadata metadata
) {
    public static ExtratoResponse from(Extrato extrato) {
        return new ExtratoResponse(
                extrato.numeroConta().formatted(),
                extrato.saldoAtual().getValor(),
                extrato.movimentacoes().stream().map(MovimentacaoResponse::from).toList(),
                Metadata.from(getLink(extrato), getPage(extrato))
        );
    }

    private static Map<String, Link> getLink(Extrato extrato) {
        String base = "/api/v1/contas";
        String numeroConta = extrato.numeroConta().formatted();
        Map<String, Link> links = new HashMap<>();
        links.put("depositar", new Link(base + "/" + numeroConta + "/depositos"));
        links.put("sacar", new Link(base + "/" + numeroConta + "/saques"));
        links.put("transferir", new Link("/api/v1/transferencias"));
        if (extrato.pagina() > 0) {
            links.put("pagina-anterior", new Link(base + "/" + numeroConta + "/extrato?pagina=" + (extrato.pagina() - 1) + "&tamanho=" + extrato.tamanho()));
        }
        if (extrato.pagina() + 1 < extrato.totalPaginas()) {
            links.put("proxima-pagina", new Link(base + "/" + numeroConta + "/extrato?pagina=" + (extrato.pagina() + 1) + "&tamanho=" + extrato.tamanho()));
        }
        return links;
    }

    private static Page getPage(Extrato extrato) {
        return Page.from(extrato);
    }
}
