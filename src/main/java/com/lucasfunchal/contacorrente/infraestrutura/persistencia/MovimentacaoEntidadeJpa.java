package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "movimentacoes")
@Getter
@Setter
@NoArgsConstructor
public class MovimentacaoEntidadeJpa {

    @Id
    private UUID id;

    @Column(name = "transacao_id", nullable = false)
    private UUID transacaoId;

    @Column(name = "conta_id", nullable = false)
    private UUID contaId;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(name = "saldo_apos", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoApos;

    @Column(name = "numero_conta_relacionada", length = 20)
    private String numeroContaRelacionada;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;
}
