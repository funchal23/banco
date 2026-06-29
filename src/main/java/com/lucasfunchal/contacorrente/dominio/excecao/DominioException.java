package com.lucasfunchal.contacorrente.dominio.excecao;

public abstract class DominioException extends RuntimeException {

    protected DominioException(String mensagem) {
        super(mensagem);
    }
}
