package com.wil.gerenciamento_de_pedidos.exceptions;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

    private final HttpStatus erroStatus;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.erroStatus = status;
    }

    public HttpStatus getStatus() {
        return erroStatus;
    }
}
