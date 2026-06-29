package com.lucasfunchal.contacorrente.infraestrutura.web.response;

import com.lucasfunchal.contacorrente.dominio.modelo.Extrato;

public record Page (
        int pagina,
        int tamanho,
        long totalElementos,
        long totalPaginas
) {
    public static Page from(Extrato extrato) {
        return new Page(
                extrato.pagina(),
                extrato.tamanho(),
                extrato.totalElementos(),
                extrato.totalPaginas()
        );
    }
}
