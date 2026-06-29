package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.Extrato;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.StatusConta;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoDocumento;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarExtratoServicoTest {

    @Mock
    private ContaRepositorio contaRepositorio;

    @Mock
    private MovimentacaoRepositorio movimentacaoRepositorio;

    @InjectMocks
    private ConsultarExtratoServico servico;

    private static final NumeroConta NUMERO = NumeroConta.fromSequence(1L);

    private Conta contaComSaldo(BigDecimal saldo) {
        return Conta.restore(UUID.randomUUID(), NUMERO,
                Documento.restore(TipoDocumento.CPF, "52998224725"),
                Dinheiro.parse(saldo), StatusConta.ATIVA, Instant.now());
    }

    @Test
    void deveRetornarExtratoComMovimentacoes() {
        Conta conta = contaComSaldo(new BigDecimal("800.00"));
        Movimentacao mov1 = Movimentacao.deposit(conta.getId(),
                Dinheiro.parse(new BigDecimal("1000.00")), Dinheiro.parse(new BigDecimal("1000.00")));
        Movimentacao mov2 = Movimentacao.withdraw(conta.getId(),
                Dinheiro.parse(new BigDecimal("200.00")), Dinheiro.parse(new BigDecimal("800.00")));
        LocalDate de = LocalDate.now().minusDays(7);
        LocalDate ate = LocalDate.now();

        when(contaRepositorio.findByNumber(NUMERO)).thenReturn(Optional.of(conta));
        when(movimentacaoRepositorio.findByAccount(eq(conta.getId()), eq(de), eq(ate), eq(0), eq(10)))
                .thenReturn(List.of(mov1, mov2));
        when(movimentacaoRepositorio.countByAccount(eq(conta.getId()), eq(de), eq(ate))).thenReturn(2L);

        Extrato extrato = servico.execute(NUMERO, de, ate, 0, 10);

        assertThat(extrato.saldoAtual()).isEqualTo(Dinheiro.parse(new BigDecimal("800.00")));
        assertThat(extrato.movimentacoes()).hasSize(2);
        assertThat(extrato.totalElementos()).isEqualTo(2L);
    }

    @Test
    void deveCalcularTotalDePaginasCorretamente() {
        Conta conta = contaComSaldo(new BigDecimal("500.00"));
        LocalDate de = LocalDate.now().minusDays(30);
        LocalDate ate = LocalDate.now();

        when(contaRepositorio.findByNumber(NUMERO)).thenReturn(Optional.of(conta));
        when(movimentacaoRepositorio.findByAccount(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of());
        when(movimentacaoRepositorio.countByAccount(any(), any(), any())).thenReturn(7L);

        Extrato extrato = servico.execute(NUMERO, de, ate, 0, 3);

        assertThat(extrato.totalPaginas()).isEqualTo(3L); // ceil(7/3) = 3
        assertThat(extrato.totalElementos()).isEqualTo(7L);
    }

    @Test
    void deveRetornarExtratoVazioQuandoNaoHaMovimentacoes() {
        Conta conta = contaComSaldo(BigDecimal.ZERO);
        LocalDate de = LocalDate.of(2020, 1, 1);
        LocalDate ate = LocalDate.of(2020, 1, 31);

        when(contaRepositorio.findByNumber(NUMERO)).thenReturn(Optional.of(conta));
        when(movimentacaoRepositorio.findByAccount(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of());
        when(movimentacaoRepositorio.countByAccount(any(), any(), any())).thenReturn(0L);

        Extrato extrato = servico.execute(NUMERO, de, ate, 0, 10);

        assertThat(extrato.movimentacoes()).isEmpty();
        assertThat(extrato.totalElementos()).isZero();
    }

    @Test
    void deveLancarExcecaoParaContaInexistente() {
        when(contaRepositorio.findByNumber(NUMERO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.execute(NUMERO, LocalDate.now().minusDays(7), LocalDate.now(), 0, 10))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }
}
