package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaEncerradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.SaldoInsuficienteException;
import com.lucasfunchal.contacorrente.dominio.excecao.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContaTest {

    private static final Documento DOC = Documento.restore(TipoDocumento.CPF, "52998224725");
    private static final NumeroConta NUMERO = NumeroConta.fromSequence(1L);

    private Conta contaAtiva(BigDecimal saldo) {
        return Conta.restore(UUID.randomUUID(), NUMERO, DOC, Dinheiro.parse(saldo), StatusConta.ATIVA, Instant.now());
    }

    private Conta contaEncerrada() {
        return Conta.restore(UUID.randomUUID(), NUMERO, DOC, Dinheiro.createZero(), StatusConta.ENCERRADA, Instant.now());
    }

    @Test
    void deveCriarContaComSaldoZeroEStatusAtivo() {
        Conta conta = Conta.open(NUMERO, DOC);

        assertThat(conta.getSaldo()).isEqualTo(Dinheiro.createZero());
        assertThat(conta.getStatus()).isEqualTo(StatusConta.ATIVA);
        assertThat(conta.getId()).isNotNull();
    }

    @Test
    void deveDepositarEAtualizarSaldo() {
        Conta conta = contaAtiva(new BigDecimal("100.00"));
        Dinheiro deposito = Dinheiro.parse(new BigDecimal("50.00"));

        Movimentacao mov = conta.deposit(deposito);

        assertThat(conta.getSaldo()).isEqualTo(Dinheiro.parse(new BigDecimal("150.00")));
        assertThat(mov.getTipo()).isEqualTo(TipoMovimentacao.DEPOSITO);
        assertThat(mov.getValor()).isEqualTo(deposito);
        assertThat(mov.getSaldoApos()).isEqualTo(Dinheiro.parse(new BigDecimal("150.00")));
    }

    @Test
    void deveRejeitarDepositoEmContaEncerrada() {
        Conta conta = contaEncerrada();

        assertThatThrownBy(() -> conta.deposit(Dinheiro.parse(new BigDecimal("100.00"))))
                .isInstanceOf(ContaEncerradaException.class);
    }

    @Test
    void deveRejeitarDepositoComValorZero() {
        Conta conta = contaAtiva(BigDecimal.ZERO);

        assertThatThrownBy(() -> conta.deposit(Dinheiro.createZero()))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveSacarEAtualizarSaldo() {
        Conta conta = contaAtiva(new BigDecimal("500.00"));
        Dinheiro saque = Dinheiro.parse(new BigDecimal("200.00"));

        Movimentacao mov = conta.withdraw(saque);

        assertThat(conta.getSaldo()).isEqualTo(Dinheiro.parse(new BigDecimal("300.00")));
        assertThat(mov.getTipo()).isEqualTo(TipoMovimentacao.SAQUE);
        assertThat(mov.getSaldoApos()).isEqualTo(Dinheiro.parse(new BigDecimal("300.00")));
    }

    @Test
    void deveRejeitarSaqueComSaldoInsuficiente() {
        Conta conta = contaAtiva(new BigDecimal("100.00"));

        assertThatThrownBy(() -> conta.withdraw(Dinheiro.parse(new BigDecimal("200.00"))))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    void deveRejeitarSaqueEmContaEncerrada() {
        Conta conta = contaEncerrada();

        assertThatThrownBy(() -> conta.withdraw(Dinheiro.parse(new BigDecimal("10.00"))))
                .isInstanceOf(ContaEncerradaException.class);
    }

    @Test
    void deveCompartilharTransacaoIdEntreDebitoECreditoDaTransferencia() {
        Conta origem = contaAtiva(new BigDecimal("500.00"));
        Conta destino = contaAtiva(BigDecimal.ZERO);
        UUID transacaoId = UUID.randomUUID();
        Dinheiro valor = Dinheiro.parse(new BigDecimal("150.00"));

        Movimentacao debito = origem.debitForTransfer(transacaoId, valor, destino.getNumeroConta().formatted());
        Movimentacao credito = destino.creditFromTransfer(transacaoId, valor, origem.getNumeroConta().formatted());

        assertThat(debito.getTransacaoId()).isEqualTo(transacaoId);
        assertThat(credito.getTransacaoId()).isEqualTo(transacaoId);
        assertThat(debito.getTipo()).isEqualTo(TipoMovimentacao.TRANSFERENCIA_DEBITO);
        assertThat(credito.getTipo()).isEqualTo(TipoMovimentacao.TRANSFERENCIA_CREDITO);
        assertThat(debito.getNumeroContaRelacionada()).isEqualTo(destino.getNumeroConta().formatted());
        assertThat(credito.getNumeroContaRelacionada()).isEqualTo(origem.getNumeroConta().formatted());
    }

    @Test
    void deveRejeitarDebitoDeTransferenciaComSaldoInsuficiente() {
        Conta conta = contaAtiva(new BigDecimal("50.00"));

        assertThatThrownBy(() -> conta.debitForTransfer(UUID.randomUUID(),
                Dinheiro.parse(new BigDecimal("100.00")), "2-2"))
                .isInstanceOf(SaldoInsuficienteException.class);
    }
}
