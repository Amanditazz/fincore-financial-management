package com.fincore.fincore.exception;

public class TransacaoInvalidaException extends RuntimeException {

    public TransacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}