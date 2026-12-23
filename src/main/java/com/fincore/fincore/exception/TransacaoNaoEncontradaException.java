package com.fincore.fincore.exception;

public class TransacaoNaoEncontradaException extends RuntimeException {

    public TransacaoNaoEncontradaException(Long id) {
        super("Transação não encontrada com o ID: " + id);
    }

}