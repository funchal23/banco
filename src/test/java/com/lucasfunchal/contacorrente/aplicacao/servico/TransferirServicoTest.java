package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.TransferenciaParaMesmaContaException;
import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.ResultadoTransferencia;
import com.lucasfunchal.contacorrente.dominio.modelo.StatusConta;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoDocumento;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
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
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferirServicoTest {

    @Mock
    private ContaRepositorio contaRepositorio;

    @Mock
    private MovimentacaoRepositorio movimentacaoRepositorio;

    @InjectMocks
    private TransferirServico servico;

    private static final Documento DOC = Documento.restore(TipoDocumento.CPF, "52998224725");

    private Conta contaComSaldo(long sequencia, BigDecimal saldo) {
        NumeroConta numero = NumeroConta.fromSequence(sequencia);
        return Conta.restore(UUID.randomUUID(), numero, DOC, Dinheiro.parse(saldo), StatusConta.ATIVA, Instant.now());
    }

    @Test
    void deveRealizarTransferenciaComSucesso() {
        NumeroConta numeroOrigem = NumeroConta.fromSequence(1L);
        NumeroConta numeroDestino = NumeroConta.fromSequence(2L);
        Conta origem = contaComSaldo(1L, new BigDecimal("500.00"));
        Conta destino = contaComSaldo(2L, BigDecimal.ZERO);
        Dinheiro valor = Dinheiro.parse(new BigDecimal("200.00"));

        when(contaRepositorio.findByNumberWithLock(numeroOrigem)).thenReturn(Optional.of(origem));
        when(contaRepositorio.findByNumberWithLock(numeroDestino)).thenReturn(Optional.of(destino));
        when(contaRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        when(movimentacaoRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));

        ResultadoTransferencia resultado = servico.execute(numeroOrigem, numeroDestino, valor);

        assertThat(origem.getSaldo()).isEqualTo(Dinheiro.parse(new BigDecimal("300.00")));
        assertThat(destino.getSaldo()).isEqualTo(Dinheiro.parse(new BigDecimal("200.00")));
        assertThat(resultado.debito().getTransacaoId()).isEqualTo(resultado.credito().getTransacaoId());
        assertThat(resultado.debito().getNumeroContaRelacionada()).isEqualTo(numeroDestino.formatted());
        assertThat(resultado.credito().getNumeroContaRelacionada()).isEqualTo(numeroOrigem.formatted());
    }

    @Test
    void deveCompartilharTransacaoIdEntreDebitoECredito() {
        NumeroConta numeroOrigem = NumeroConta.fromSequence(1L);
        NumeroConta numeroDestino = NumeroConta.fromSequence(2L);
        Conta origem = contaComSaldo(1L, new BigDecimal("500.00"));
        Conta destino = contaComSaldo(2L, BigDecimal.ZERO);

        when(contaRepositorio.findByNumberWithLock(numeroOrigem)).thenReturn(Optional.of(origem));
        when(contaRepositorio.findByNumberWithLock(numeroDestino)).thenReturn(Optional.of(destino));
        when(contaRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        when(movimentacaoRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));

        ResultadoTransferencia resultado = servico.execute(numeroOrigem, numeroDestino,
                Dinheiro.parse(new BigDecimal("100.00")));

        assertThat(resultado.debito().getTransacaoId())
                .isNotNull()
                .isEqualTo(resultado.credito().getTransacaoId());
    }

    @Test
    void deveRejeitarTransferenciaParaMesmaConta() {
        NumeroConta numero = NumeroConta.fromSequence(1L);

        assertThatThrownBy(() -> servico.execute(numero, numero, Dinheiro.parse(new BigDecimal("100.00"))))
                .isInstanceOf(TransferenciaParaMesmaContaException.class);

        verify(contaRepositorio, never()).findByNumberWithLock(any());
    }

    @Test
    void deveLancarExcecaoParaContaOrigemInexistente() {
        NumeroConta numeroOrigem = NumeroConta.fromSequence(1L);
        NumeroConta numeroDestino = NumeroConta.fromSequence(2L);

        // origem(1) < destino(2), então origem é bloqueada primeiro e retorna vazio
        when(contaRepositorio.findByNumberWithLock(numeroOrigem)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.execute(numeroOrigem, numeroDestino,
                Dinheiro.parse(new BigDecimal("100.00"))))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }

    @Test
    void deveAdquirirLocksNaOrdemCrescenteQuandoOrigemTemNumeroMenor() {
        // origem=1, destino=2 → deve bloquear 1 primeiro, depois 2
        NumeroConta numeroOrigem = NumeroConta.fromSequence(1L);
        NumeroConta numeroDestino = NumeroConta.fromSequence(2L);
        Conta origem = contaComSaldo(1L, new BigDecimal("500.00"));
        Conta destino = contaComSaldo(2L, BigDecimal.ZERO);

        when(contaRepositorio.findByNumberWithLock(numeroOrigem)).thenReturn(Optional.of(origem));
        when(contaRepositorio.findByNumberWithLock(numeroDestino)).thenReturn(Optional.of(destino));
        when(contaRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        when(movimentacaoRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));

        servico.execute(numeroOrigem, numeroDestino, Dinheiro.parse(new BigDecimal("100.00")));

        InOrder ordemDeLocks = inOrder(contaRepositorio);
        ordemDeLocks.verify(contaRepositorio).findByNumberWithLock(numeroOrigem);
        ordemDeLocks.verify(contaRepositorio).findByNumberWithLock(numeroDestino);
    }

    @Test
    void deveAdquirirLocksNaOrdemCrescenteQuandoDestinoTemNumeroMenor() {
        // origem=2, destino=1 → deve bloquear 1 (destino) primeiro, depois 2 (origem)
        // Isso garante a mesma ordem independente da direção da transferência
        NumeroConta numeroOrigem = NumeroConta.fromSequence(2L);
        NumeroConta numeroDestino = NumeroConta.fromSequence(1L);
        Conta origem = contaComSaldo(2L, new BigDecimal("500.00"));
        Conta destino = contaComSaldo(1L, BigDecimal.ZERO);

        when(contaRepositorio.findByNumberWithLock(numeroDestino)).thenReturn(Optional.of(destino));
        when(contaRepositorio.findByNumberWithLock(numeroOrigem)).thenReturn(Optional.of(origem));
        when(contaRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        when(movimentacaoRepositorio.save(any())).thenAnswer(i -> i.getArgument(0));

        servico.execute(numeroOrigem, numeroDestino, Dinheiro.parse(new BigDecimal("100.00")));

        // Invariante anti-deadlock: conta com número MENOR é sempre bloqueada primeiro
        InOrder ordemDeLocks = inOrder(contaRepositorio);
        ordemDeLocks.verify(contaRepositorio).findByNumberWithLock(numeroDestino); // 1 < 2
        ordemDeLocks.verify(contaRepositorio).findByNumberWithLock(numeroOrigem);
    }
}
