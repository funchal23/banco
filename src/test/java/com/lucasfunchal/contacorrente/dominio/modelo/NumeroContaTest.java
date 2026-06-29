package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.DigitoVerificadorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NumeroContaTest {

    @Test
    void deveCalcularDigitoVerificadorComoUltimoDigito() {
        NumeroConta conta = NumeroConta.fromSequence(1234L);

        assertThat(conta.getNumero()).isEqualTo(1234L);
        assertThat(conta.getDigitoVerificador()).isEqualTo(4);
    }

    @Test
    void deveGerarDigitoZeroParaMultiplosDeDez() {
        NumeroConta conta = NumeroConta.fromSequence(10L);

        assertThat(conta.getDigitoVerificador()).isEqualTo(0);
    }

    @Test
    void deveRejeitarSequenciaZeroOuNegativa() {
        assertThatThrownBy(() -> NumeroConta.fromSequence(0L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NumeroConta.fromSequence(-1L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveAceitarFormatoValido() {
        NumeroConta conta = NumeroConta.parse("1234-4");

        assertThat(conta.getNumero()).isEqualTo(1234L);
        assertThat(conta.getDigitoVerificador()).isEqualTo(4);
    }

    @Test
    void deveRejeitarDigitoVerificadorIncorreto() {
        assertThatThrownBy(() -> NumeroConta.parse("1234-9"))
                .isInstanceOf(DigitoVerificadorInvalidoException.class);
    }

    @Test
    void deveRejeitarFormatoSemSeparador() {
        assertThatThrownBy(() -> NumeroConta.parse("12344"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveFormatarCorretamente() {
        NumeroConta conta = NumeroConta.fromSequence(42L);

        assertThat(conta.formatted()).isEqualTo("42-2");
    }

    @Test
    void deveIgnorarDigitoVerificadorNaComparacao() {
        NumeroConta a = NumeroConta.from(1L, 1);
        NumeroConta b = NumeroConta.from(1L, 9);

        assertThat(a).isEqualTo(b);
    }
}
