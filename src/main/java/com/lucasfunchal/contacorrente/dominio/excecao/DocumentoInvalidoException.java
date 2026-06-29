package com.lucasfunchal.contacorrente.dominio.excecao;

public class DocumentoInvalidoException extends DominioException {

    public DocumentoInvalidoException(String valorBruto) {
        super("CPF/CNPJ inválido: " + valorBruto);
    }
}
