package com.lucasfunchal.contacorrente.dominio.porta.saida;

import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MovimentacaoRepositorio {

    Movimentacao save(Movimentacao movimentacao);

    List<Movimentacao> findByAccount(UUID contaId, LocalDate de, LocalDate ate, int pagina, int tamanho);

    long countByAccount(UUID contaId, LocalDate de, LocalDate ate);
}
