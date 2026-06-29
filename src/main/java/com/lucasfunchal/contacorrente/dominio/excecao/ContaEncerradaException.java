package com.lucasfunchal.contacorrente.dominio.excecao;

import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

public class ContaEncerradaException extends DominioException {

    public ContaEncerradaException(NumeroConta numeroConta) {
        super("Conta encerrada, não é possível movimentar: " + numeroConta);
    }
}
