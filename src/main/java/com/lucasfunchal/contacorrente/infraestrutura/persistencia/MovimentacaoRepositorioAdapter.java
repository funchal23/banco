package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoMovimentacao;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MovimentacaoRepositorioAdapter implements MovimentacaoRepositorio {

    private final MovimentacaoJpaRepositorio jpa;

    @Override
    public Movimentacao save(Movimentacao movimentacao) {
        jpa.save(toEntity(movimentacao));
        return movimentacao;
    }

    @Override
    public List<Movimentacao> findByAccount(UUID contaId, LocalDate de, LocalDate ate, int pagina, int tamanho) {
        Instant inicio = de.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant fim = ate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        return jpa.findByContaIdAndPeriod(contaId, inicio, fim, PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public long countByAccount(UUID contaId, LocalDate de, LocalDate ate) {
        Instant inicio = de.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant fim = ate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        return jpa.countByContaIdAndPeriod(contaId, inicio, fim);
    }

    private MovimentacaoEntidadeJpa toEntity(Movimentacao m) {
        MovimentacaoEntidadeJpa e = new MovimentacaoEntidadeJpa();
        e.setId(m.getId());
        e.setTransacaoId(m.getTransacaoId());
        e.setContaId(m.getContaId());
        e.setTipo(m.getTipo().name());
        e.setValor(m.getValor().getValor());
        e.setSaldoApos(m.getSaldoApos().getValor());
        e.setNumeroContaRelacionada(m.getNumeroContaRelacionada());
        e.setCriadoEm(m.getCriadoEm());
        return e;
    }

    private Movimentacao toDomain(MovimentacaoEntidadeJpa e) {
        return Movimentacao.restore(
                e.getId(),
                e.getTransacaoId(),
                e.getContaId(),
                TipoMovimentacao.valueOf(e.getTipo()),
                Dinheiro.parse(e.getValor()),
                Dinheiro.parse(e.getSaldoApos()),
                e.getNumeroContaRelacionada(),
                e.getCriadoEm()
        );
    }
}
