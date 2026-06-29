package com.lucasfunchal.contacorrente.dominio.excecao;

import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

public class TransferenciaParaMesmaContaException extends DominioException {

    public TransferenciaParaMesmaContaException(NumeroConta numeroConta) {
        super("Não é possível transferir de uma conta para ela mesma: " + numeroConta);
    }
}
