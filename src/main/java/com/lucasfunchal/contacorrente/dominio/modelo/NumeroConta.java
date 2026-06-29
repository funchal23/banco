package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.DigitoVerificadorInvalidoException;
import lombok.Getter;

import java.util.Objects;

@Getter
public final class NumeroConta {

    private final long numero;
    private final int digitoVerificador;

    private NumeroConta(long numero, int digitoVerificador) {
        this.numero = numero;
        this.digitoVerificador = digitoVerificador;
    }

    public static NumeroConta fromSequence(long numeroConta) {
        if (numeroConta <= 0) {
            throw new IllegalArgumentException("número de conta deve ser positivo: " + numeroConta);
        }
        return new NumeroConta(numeroConta, calcularDigitoVerificador(numeroConta));
    }

    public static NumeroConta from(long numero, int digito) {
        return new NumeroConta(numero, digito);
    }

    public static NumeroConta parse(String texto) {
        Objects.requireNonNull(texto, "número da conta não pode ser nulo");
        String[] partes = texto.trim().split("-");
        if (partes.length != 2) {
            throw new IllegalArgumentException("formato esperado \"numero-digito\": " + texto);
        }
        long numero = Long.parseLong(partes[0]);
        int digito = Integer.parseInt(partes[1]);
        int digitoEsperado = calcularDigitoVerificador(numero);
        if (digitoEsperado != digito) {
            throw new DigitoVerificadorInvalidoException(numero, digito);
        }
        return from(numero, digito);
    }

    private static int calcularDigitoVerificador(long numero) {
        return (int) (numero % 10);
    }

    public String formatted() {
        return numero + "-" + digitoVerificador;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NumeroConta outro)) return false;
        return numero == outro.numero;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    @Override
    public String toString() {
        return formatted();
    }
}
