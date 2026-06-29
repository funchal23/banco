package com.lucasfunchal.contacorrente.dominio.porta.entrada;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;

public interface AbrirContaCasoDeUso {

    Conta execute(Documento documento);
}
