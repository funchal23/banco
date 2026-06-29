package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DinheiroTest {

    @Test
    void deveAceitarValorZero() {
        Dinheiro dinheiro = Dinheiro.parse(BigDecimal.ZERO);
        assertThat(dinheiro.getValor()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void deveRejeitarValorNegativo() {
        assertThatThrownBy(() -> Dinheiro.parse(new BigDecimal("-0.01")))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveRejeitarNulo() {
        assertThatThrownBy(() -> Dinheiro.parse(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveSomarCorretamente() {
        Dinheiro a = Dinheiro.parse(new BigDecimal("100.50"));
        Dinheiro b = Dinheiro.parse(new BigDecimal("50.25"));

        assertThat(a.add(b)).isEqualTo(Dinheiro.parse(new BigDecimal("150.75")));
    }

    @Test
    void deveSubtrairCorretamente() {
        Dinheiro a = Dinheiro.parse(new BigDecimal("200.00"));
        Dinheiro b = Dinheiro.parse(new BigDecimal("75.50"));

        assertThat(a.subtract(b)).isEqualTo(Dinheiro.parse(new BigDecimal("124.50")));
    }

    @Test
    void deveRejeitarSubtracaoQueResultaEmNegativo() {
        Dinheiro a = Dinheiro.parse(new BigDecimal("50.00"));
        Dinheiro b = Dinheiro.parse(new BigDecimal("100.00"));

        assertThatThrownBy(() -> a.subtract(b))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveIdentificarValorPositivo() {
        assertThat(Dinheiro.parse(new BigDecimal("0.01")).isPositive()).isTrue();
        assertThat(Dinheiro.createZero().isPositive()).isFalse();
    }

    @Test
    void deveCompararMaiorOuIgual() {
        Dinheiro cem = Dinheiro.parse(new BigDecimal("100.00"));
        Dinheiro cinquenta = Dinheiro.parse(new BigDecimal("50.00"));

        assertThat(cem.isGreaterOrEqualTo(cinquenta)).isTrue();
        assertThat(cem.isGreaterOrEqualTo(cem)).isTrue();
        assertThat(cinquenta.isGreaterOrEqualTo(cem)).isFalse();
    }

    @Test
    void deveConsiderarIguaisComEscalasDiferentes() {
        Dinheiro a = Dinheiro.parse(new BigDecimal("100.0"));
        Dinheiro b = Dinheiro.parse(new BigDecimal("100.00"));

        assertThat(a).isEqualTo(b);
    }
}
