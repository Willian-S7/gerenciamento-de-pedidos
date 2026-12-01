package com.wil.gerenciamento_de_pedidos.dto.response;

import java.time.LocalDateTime;

public record ErroResponse(
    int status,
    String mensagem,
    LocalDateTime timestamp
) {

}
