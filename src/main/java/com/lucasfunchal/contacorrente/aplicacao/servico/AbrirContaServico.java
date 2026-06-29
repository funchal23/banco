package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.AbrirContaCasoDeUso;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AbrirContaServico implements AbrirContaCasoDeUso {

    private final ContaRepositorio contaRepositorio;

    @Override
    public Conta execute(Documento documento) {
        long numero = contaRepositorio.nextAccountNumber();
        NumeroConta numeroConta = NumeroConta.fromSequence(numero);
        Conta conta = Conta.open(numeroConta, documento);
        return contaRepositorio.save(conta);
    }
}
