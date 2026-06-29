package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChaveIdempotenciaJpaRepositorio extends JpaRepository<ChaveIdempotenciaEntidadeJpa, String> {}
