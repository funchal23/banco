package com.lucasfunchal.contacorrente.dominio.excecao;

import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

public class ContaNaoEncontradaException extends DominioException {

    public ContaNaoEncontradaException(NumeroConta numeroConta) {
        super("Conta não encontrada: " + numeroConta);
    }
}
