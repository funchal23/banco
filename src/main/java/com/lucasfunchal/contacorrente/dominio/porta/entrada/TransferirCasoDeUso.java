package com.lucasfunchal.contacorrente.dominio.porta.entrada;

import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.ResultadoTransferencia;

public interface TransferirCasoDeUso {

    ResultadoTransferencia execute(NumeroConta numeroContaOrigem, NumeroConta numeroContaDestino, Dinheiro valor);
}
