package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contas")
@Getter
@Setter
@NoArgsConstructor
public class ContaEntidadeJpa {

    @Id
    private UUID id;

    @Column(name = "numero_conta", nullable = false, unique = true)
    private long numeroConta;

    @Column(name = "digito_verificador", nullable = false)
    private int digitoVerificador;

    @Column(name = "tipo_documento", nullable = false, length = 4)
    private String tipoDocumento;

    @Column(name = "numero_documento", nullable = false, unique = true, length = 14)
    private String numeroDocumento;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;
}
