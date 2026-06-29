package com.lucasfunchal.contacorrente.dominio.modelo;

import java.time.LocalDate;
import java.util.List;

public record Extrato(
        NumeroConta numeroConta,
        Dinheiro saldoAtual,
        LocalDate de,
        LocalDate ate,
        List<Movimentacao> movimentacoes,
        int pagina,
        int tamanho,
        long totalElementos,
        long totalPaginas
) {
}
