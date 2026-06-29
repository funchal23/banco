package com.lucasfunchal.contacorrente.dominio.modelo;

import br.com.caelum.stella.validation.CNPJValidator;
import br.com.caelum.stella.validation.CPFValidator;
import com.lucasfunchal.contacorrente.dominio.excecao.DocumentoInvalidoException;
import lombok.Getter;

import java.util.Objects;

@Getter
public final class Documento {

    private final TipoDocumento tipo;
    private final String numero;

    private Documento(TipoDocumento tipo, String numero) {
        this.tipo = tipo;
        this.numero = numero;
    }

    public static Documento restore(TipoDocumento tipo, String numero) {
        return new Documento(tipo, numero);
    }

    public static Documento parse(String documento) {
        Objects.requireNonNull(documento, "documento não pode ser nulo");
        String numero = documento.replaceAll("\\D", "");

        TipoDocumento tipo = switch (numero.length()) {
            case 11 -> TipoDocumento.CPF;
            case 14 -> TipoDocumento.CNPJ;
            default -> throw new DocumentoInvalidoException(documento);
        };

        boolean valido = switch (tipo) {
            case CPF  -> new CPFValidator().invalidMessagesFor(numero).isEmpty();
            case CNPJ -> new CNPJValidator().invalidMessagesFor(numero).isEmpty();
        };

        if (!valido) {
            throw new DocumentoInvalidoException(documento);
        }
        return new Documento(tipo, numero);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Documento outro)) return false;
        return tipo == outro.tipo && numero.equals(outro.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, numero);
    }

    @Override
    public String toString() {
        return numero;
    }
}
