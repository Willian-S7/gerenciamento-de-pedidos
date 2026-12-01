package com.wil.gerenciamento_de_pedidos.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.wil.gerenciamento_de_pedidos.dto.response.ErroResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErroResponse> handleBusinessException(BusinessException error) {
        
        ErroResponse erroResponse = new ErroResponse(
            error.getStatus().value(),
            error.getMessage(),
            java.time.LocalDateTime.now()
        );
        return ResponseEntity.status(erroResponse.status()).body(erroResponse);
    }
}
