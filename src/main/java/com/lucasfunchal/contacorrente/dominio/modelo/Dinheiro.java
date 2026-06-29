package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.ValorInvalidoException;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;


@Getter
public final class Dinheiro {

    private final BigDecimal valor;

    private Dinheiro(BigDecimal valor) {
        this.valor = valor;
    }

    public static Dinheiro createZero() {
        return new Dinheiro(BigDecimal.ZERO);
    }

    public static Dinheiro parse(BigDecimal valor) {
        Objects.requireNonNull(valor, "valor não pode ser nulo");
        if (valor.signum() < 0) {
            throw new ValorInvalidoException("Valor monetário não pode ser negativo: " + valor);
        }
        return new Dinheiro(valor);
    }

    public Dinheiro add(Dinheiro valorAdicionado) {
        return Dinheiro.parse(this.valor.add(valorAdicionado.valor));
    }

    public Dinheiro subtract(Dinheiro valorSubtraido) {
        return Dinheiro.parse(this.valor.subtract(valorSubtraido.valor));
    }

    public boolean isGreaterOrEqualTo(Dinheiro valorEmComparacao) {
        return this.valor.compareTo(valorEmComparacao.valor) >= 0;
    }

    public boolean isPositive() {
        return this.valor.signum() > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Dinheiro outro)) return false;
        return this.valor.compareTo(outro.valor) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return valor.toPlainString();
    }
}
