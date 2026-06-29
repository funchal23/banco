package com.lucasfunchal.contacorrente.dominio.porta.entrada;

import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Movimentacao;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

public interface SacarCasoDeUso {

    Movimentacao execute(NumeroConta numeroConta, Dinheiro valor);
}
