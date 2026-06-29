package com.lucasfunchal.contacorrente.dominio.porta.entrada;

import com.lucasfunchal.contacorrente.dominio.modelo.Extrato;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

import java.time.LocalDate;

public interface ConsultarExtratoCasoDeUso {

    Extrato execute(NumeroConta numeroConta, LocalDate de, LocalDate ate, int pagina, int tamanho);
}
