package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.DepositarCasoDeUso;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class DepositarServico implements DepositarCasoDeUso {

    private final ContaRepositorio contaRepositorio;
    private final MovimentacaoRepositorio movimentacaoRepositorio;

    @Override
    public Movimentacao execute(NumeroConta numeroConta, Dinheiro valor) {
        Conta conta = contaRepositorio.findByNumberWithLock(numeroConta)
                .orElseThrow(() -> new ContaNaoEncontradaException(numeroConta));
        Movimentacao movimentacao = conta.deposit(valor);
        contaRepositorio.save(conta);
        return movimentacaoRepositorio.save(movimentacao);
    }
}
