package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.SaldoInsuficienteException;
import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.StatusConta;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoDocumento;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoMovimentacao;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SacarServicoTest {

    @Mock
    private ContaRepositorio contaRepositorio;

    @Mock
    private MovimentacaoRepositorio movimentacaoRepositorio;

    @InjectMocks
    private SacarServico servico;

    private static final NumeroConta NUMERO = NumeroConta.fromSequence(1L);

    private Conta contaComSaldo(BigDecimal saldo) {
        return Conta.restore(UUID.randomUUID(), NUMERO,
                Documento.restore(TipoDocumento.CPF, "52998224725"),
                Dinheiro.parse(saldo), StatusConta.ATIVA, Instant.now());
    }

    @Test
    void deveSacarComSucesso() {
        Conta conta = contaComSaldo(new BigDecimal("1000.00"));
        Dinheiro saque = Dinheiro.parse(new BigDecimal("300.00"));
        when(contaRepositorio.findByNumberWithLock(NUMERO)).thenReturn(Optional.of(conta));
        when(contaRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        when(movimentacaoRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));

        Movimentacao mov = servico.execute(NUMERO, saque);

        assertThat(mov.getTipo()).isEqualTo(TipoMovimentacao.SAQUE);
        assertThat(mov.getValor()).isEqualTo(saque);
        assertThat(conta.getSaldo()).isEqualTo(Dinheiro.parse(new BigDecimal("700.00")));
    }

    @Test
    void deveUsarLockPessimistaNaBuscaDaConta() {
        Conta conta = contaComSaldo(new BigDecimal("500.00"));
        when(contaRepositorio.findByNumberWithLock(NUMERO)).thenReturn(Optional.of(conta));
        when(contaRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        when(movimentacaoRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));

        servico.execute(NUMERO, Dinheiro.parse(new BigDecimal("100.00")));

        verify(contaRepositorio).findByNumberWithLock(NUMERO);
        verify(contaRepositorio, never()).findByNumber(any());
    }

    @Test
    void deveLancarExcecaoParaContaInexistente() {
        when(contaRepositorio.findByNumberWithLock(NUMERO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.execute(NUMERO, Dinheiro.parse(new BigDecimal("100.00"))))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }

    @Test
    void devePropagarsaldoInsuficiente() {
        Conta conta = contaComSaldo(new BigDecimal("50.00"));
        when(contaRepositorio.findByNumberWithLock(NUMERO)).thenReturn(Optional.of(conta));

        assertThatThrownBy(() -> servico.execute(NUMERO, Dinheiro.parse(new BigDecimal("200.00"))))
                .isInstanceOf(SaldoInsuficienteException.class);

        verify(movimentacaoRepositorio, never()).save(any());
    }
}
