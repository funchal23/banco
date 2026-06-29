package com.lucasfunchal.contacorrente.dominio.porta.saida;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;

import java.util.Optional;

public interface ContaRepositorio {

    Conta save(Conta conta);

    Optional<Conta> findByNumber(NumeroConta numeroConta);

    Optional<Conta> findByNumberWithLock(NumeroConta numeroConta);

    long nextAccountNumber();
}
