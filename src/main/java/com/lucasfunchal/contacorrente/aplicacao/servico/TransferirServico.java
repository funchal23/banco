package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.TransferenciaParaMesmaContaException;
import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.ResultadoTransferencia;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.TransferirCasoDeUso;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class TransferirServico implements TransferirCasoDeUso {

    private final ContaRepositorio contaRepositorio;
    private final MovimentacaoRepositorio movimentacaoRepositorio;

    @Override
    public ResultadoTransferencia execute(NumeroConta numeroContaOrigem, NumeroConta numeroContaDestino, Dinheiro valor) {
        if (numeroContaOrigem.equals(numeroContaDestino)) {
            throw new TransferenciaParaMesmaContaException(numeroContaOrigem);
        }

        boolean origemPrimeiro = numeroContaOrigem.getNumero() < numeroContaDestino.getNumero();
        NumeroConta primeiro = origemPrimeiro ? numeroContaOrigem : numeroContaDestino;
        NumeroConta segundo = origemPrimeiro ? numeroContaDestino : numeroContaOrigem;

        Conta contaPrimeiro = contaRepositorio.findByNumberWithLock(primeiro)
                .orElseThrow(() -> new ContaNaoEncontradaException(primeiro));
        Conta contaSegundo = contaRepositorio.findByNumberWithLock(segundo)
                .orElseThrow(() -> new ContaNaoEncontradaException(segundo));

        Conta contaOrigem = origemPrimeiro ? contaPrimeiro : contaSegundo;
        Conta contaDestino = origemPrimeiro ? contaSegundo : contaPrimeiro;
        UUID transacaoId = UUID.randomUUID();
        Movimentacao debito = contaOrigem.debitForTransfer(transacaoId, valor, contaDestino.getNumeroConta().formatted());
        Movimentacao credito = contaDestino.creditFromTransfer(transacaoId, valor, contaOrigem.getNumeroConta().formatted());

        contaRepositorio.save(contaOrigem);
        contaRepositorio.save(contaDestino);
        movimentacaoRepositorio.save(debito);
        movimentacaoRepositorio.save(credito);

        return new ResultadoTransferencia(debito, credito);
    }
}
