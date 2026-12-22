
package com.fincore.fincore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.fincore.fincore.exception.RecorrenciaInvalidaException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TransacaoNaoEncontradaException.class)
    public ResponseEntity<String> tratarTransacaoNaoEncontrada(
            TransacaoNaoEncontradaException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    @ExceptionHandler(RecorrenciaNaoEncontradaException.class)
    public ResponseEntity<String> tratarRecorrenciaNaoEncontrada(
            RecorrenciaNaoEncontradaException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    @ExceptionHandler(TransacaoInvalidaException.class)
    public ResponseEntity<String> tratarTransacaoInvalida(
            TransacaoInvalidaException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(exception.getMessage());
    }
    @ExceptionHandler(RecorrenciaInvalidaException.class)
    public ResponseEntity<String> tratarRecorrenciaInvalida(
            RecorrenciaInvalidaException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(exception.getMessage());
    }
}
