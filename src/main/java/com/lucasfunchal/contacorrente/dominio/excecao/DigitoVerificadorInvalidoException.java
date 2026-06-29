package com.lucasfunchal.contacorrente.dominio.excecao;

public class DigitoVerificadorInvalidoException extends DominioException {

    public DigitoVerificadorInvalidoException(long numero, int digitoInformado) {
        super("Dígito verificador inválido para a conta " + numero + ": " + digitoInformado);
    }
}
