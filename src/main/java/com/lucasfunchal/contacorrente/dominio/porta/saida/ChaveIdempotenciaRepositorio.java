package com.lucasfunchal.contacorrente.dominio.porta.saida;

import com.lucasfunchal.contacorrente.dominio.modelo.ChaveIdempotencia;

import java.util.Optional;

public interface ChaveIdempotenciaRepositorio {
    Optional<ChaveIdempotencia> findByChave(String chave);
    void save(ChaveIdempotencia chaveIdempotencia);
}
