package com.lucasfunchal.contacorrente.dominio.excecao;

import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

public class SaldoInsuficienteException extends DominioException {

    public SaldoInsuficienteException(NumeroConta numeroConta, Dinheiro valorSolicitado, Dinheiro saldoDisponivel) {
        super("Saldo insuficiente na conta " + numeroConta + ": solicitado " + valorSolicitado
                + ", disponível " + saldoDisponivel);
    }
}
