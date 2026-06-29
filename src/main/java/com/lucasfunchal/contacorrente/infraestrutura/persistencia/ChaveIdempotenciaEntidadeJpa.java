package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "chaves_idempotencia")
@Getter
@Setter
@NoArgsConstructor
public class ChaveIdempotenciaEntidadeJpa {

    @Id
    private String chave;

    @Column(name = "resposta", nullable = false, columnDefinition = "TEXT")
    private String resposta;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;
}
