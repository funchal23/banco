package com.lucasfunchal.contacorrente.dominio.modelo;

import lombok.Getter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class Movimentacao {

    private final UUID id;
    private final UUID transacaoId;
    private final UUID contaId;
    private final TipoMovimentacao tipo;
    private final Dinheiro valor;
    private final Dinheiro saldoApos;
    private final String numeroContaRelacionada;
    private final Instant criadoEm;

    private Movimentacao(UUID id, UUID transacaoId, UUID contaId, TipoMovimentacao tipo, Dinheiro valor,
                          Dinheiro saldoApos, String numeroContaRelacionada, Instant criadoEm) {
        this.id = id;
        this.transacaoId = transacaoId;
        this.contaId = contaId;
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.numeroContaRelacionada = numeroContaRelacionada;
        this.criadoEm = criadoEm;
    }

    public static Movimentacao deposit(UUID contaId, Dinheiro valor, Dinheiro saldoApos) {
        UUID id = UUID.randomUUID();
        return new Movimentacao(id, id, contaId, TipoMovimentacao.DEPOSITO, valor, saldoApos, null, Instant.now());
    }

    public static Movimentacao withdraw(UUID contaId, Dinheiro valor, Dinheiro saldoApos) {
        UUID id = UUID.randomUUID();
        return new Movimentacao(id, id, contaId, TipoMovimentacao.SAQUE, valor, saldoApos, null, Instant.now());
    }

    public static Movimentacao transferDebit(UUID transacaoId, UUID contaId, Dinheiro valor, Dinheiro saldoApos,
                                              String numeroContaDestino) {
        return new Movimentacao(UUID.randomUUID(), transacaoId, contaId, TipoMovimentacao.TRANSFERENCIA_DEBITO,
                valor, saldoApos, numeroContaDestino, Instant.now());
    }

    public static Movimentacao transferCredit(UUID transacaoId, UUID contaId, Dinheiro valor, Dinheiro saldoApos,
                                               String numeroContaOrigem) {
        return new Movimentacao(UUID.randomUUID(), transacaoId, contaId, TipoMovimentacao.TRANSFERENCIA_CREDITO,
                valor, saldoApos, numeroContaOrigem, Instant.now());
    }

    public static Movimentacao restore(UUID id, UUID transacaoId, UUID contaId, TipoMovimentacao tipo,
                                       Dinheiro valor, Dinheiro saldoApos, String numeroContaRelacionada,
                                       Instant criadoEm) {
        return new Movimentacao(id, transacaoId, contaId, tipo, valor, saldoApos, numeroContaRelacionada, criadoEm);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movimentacao outra)) return false;
        return id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
