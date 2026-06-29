package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ContaJpaRepositorio extends JpaRepository<ContaEntidadeJpa, UUID> {

    Optional<ContaEntidadeJpa> findByNumeroConta(long numeroConta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ContaEntidadeJpa c WHERE c.numeroConta = :numeroConta")
    Optional<ContaEntidadeJpa> findByNumeroContaWithLock(@Param("numeroConta") long numeroConta);

    @Query(value = "SELECT nextval('seq_numero_conta')", nativeQuery = true)
    long nextAccountNumber();
}
