package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Extrato;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.ConsultarExtratoCasoDeUso;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import com.lucasfunchal.contacorrente.dominio.porta.saida.MovimentacaoRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ConsultarExtratoServico implements ConsultarExtratoCasoDeUso {

    private final ContaRepositorio contaRepositorio;
    private final MovimentacaoRepositorio movimentacaoRepositorio;

    @Override
    public Extrato execute(NumeroConta numeroConta, LocalDate de, LocalDate ate, int pagina, int tamanho) {
        Conta conta = contaRepositorio.findByNumber(numeroConta)
                .orElseThrow(() -> new ContaNaoEncontradaException(numeroConta));
        List<Movimentacao> movimentacoes = movimentacaoRepositorio.findByAccount(conta.getId(), de, ate, pagina, tamanho);
        long total = movimentacaoRepositorio.countByAccount(conta.getId(), de, ate);
        long totalPaginas = tamanho == 0 ? 0 : (total + tamanho - 1) / tamanho;
        return new Extrato(numeroConta, conta.getSaldo(), de, ate, movimentacoes, pagina, tamanho, total, totalPaginas);
    }
}
