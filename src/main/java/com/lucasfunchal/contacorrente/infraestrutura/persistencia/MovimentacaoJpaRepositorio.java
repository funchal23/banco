package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MovimentacaoJpaRepositorio extends JpaRepository<MovimentacaoEntidadeJpa, UUID> {

    @Query("""
            SELECT m FROM MovimentacaoEntidadeJpa m
            WHERE m.contaId = :contaId
              AND m.criadoEm >= :de
              AND m.criadoEm < :ate
            ORDER BY m.criadoEm DESC
            """)
    List<MovimentacaoEntidadeJpa> findByContaIdAndPeriod(
            @Param("contaId") UUID contaId,
            @Param("de") Instant de,
            @Param("ate") Instant ate,
            Pageable pageable);

    @Query("""
            SELECT COUNT(m) FROM MovimentacaoEntidadeJpa m
            WHERE m.contaId = :contaId
              AND m.criadoEm >= :de
              AND m.criadoEm < :ate
            """)
    long countByContaIdAndPeriod(
            @Param("contaId") UUID contaId,
            @Param("de") Instant de,
            @Param("ate") Instant ate);
}