package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaEncerradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.SaldoInsuficienteException;
import com.lucasfunchal.contacorrente.dominio.excecao.ValorInvalidoException;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class Conta {

    private final UUID id;
    private final NumeroConta numeroConta;
    private final Documento documento;
    private Dinheiro saldo;
    private StatusConta status;
    private final Instant criadoEm;

    private Conta(UUID id, NumeroConta numeroConta, Documento documento, Dinheiro saldo, StatusConta status,
                   Instant criadoEm) {
        this.id = id;
        this.numeroConta = numeroConta;
        this.documento = documento;
        this.saldo = saldo;
        this.status = status;
        this.criadoEm = criadoEm;
    }

    public static Conta open(NumeroConta numeroConta, Documento documento) {
        Objects.requireNonNull(numeroConta, "número da conta não pode ser nulo");
        Objects.requireNonNull(documento, "documento não pode ser nulo");
        return new Conta(UUID.randomUUID(), numeroConta, documento, Dinheiro.createZero(), StatusConta.ATIVA, Instant.now());
    }

    public static Conta restore(UUID id, NumeroConta numeroConta, Documento documento, Dinheiro saldo,
                                 StatusConta status, Instant criadoEm) {
        return new Conta(id, numeroConta, documento, saldo, status, criadoEm);
    }

    public Movimentacao deposit(Dinheiro valor) {
        validateActive();
        validatePositiveAmount(valor);
        this.saldo = this.saldo.add(valor);
        return Movimentacao.deposit(this.id, valor, this.saldo);
    }

    public Movimentacao withdraw(Dinheiro valor) {
        validateActive();
        validatePositiveAmount(valor);
        validateSufficientBalance(valor);
        this.saldo = this.saldo.subtract(valor);
        return Movimentacao.withdraw(this.id, valor, this.saldo);
    }

    public Movimentacao debitForTransfer(UUID transacaoId, Dinheiro valor, String numeroContaDestino) {
        validateActive();
        validatePositiveAmount(valor);
        validateSufficientBalance(valor);
        this.saldo = this.saldo.subtract(valor);
        return Movimentacao.transferDebit(transacaoId, this.id, valor, this.saldo, numeroContaDestino);
    }

    public Movimentacao creditFromTransfer(UUID transacaoId, Dinheiro valor, String numeroContaOrigem) {
        validateActive();
        this.saldo = this.saldo.add(valor);
        return Movimentacao.transferCredit(transacaoId, this.id, valor, this.saldo, numeroContaOrigem);
    }

    private void validateActive() {
        if (status != StatusConta.ATIVA) {
            throw new ContaEncerradaException(numeroConta);
        }
    }

    private void validatePositiveAmount(Dinheiro valor) {
        if (!valor.isPositive()) {
            throw new ValorInvalidoException("Valor da movimentação deve ser maior que zero: " + valor);
        }
    }

    private void validateSufficientBalance(Dinheiro valor) {
        if (!this.saldo.isGreaterOrEqualTo(valor)) {
            throw new SaldoInsuficienteException(numeroConta, valor, this.saldo);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Conta outra)) return false;
        return id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
