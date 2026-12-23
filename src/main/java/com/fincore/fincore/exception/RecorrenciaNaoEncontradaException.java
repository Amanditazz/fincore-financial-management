
package com.fincore.fincore.exception;

public class RecorrenciaNaoEncontradaException extends RuntimeException {

    public RecorrenciaNaoEncontradaException(Long id) {
        super("Recorrência não encontrada com o ID: " + id);
    }
}
