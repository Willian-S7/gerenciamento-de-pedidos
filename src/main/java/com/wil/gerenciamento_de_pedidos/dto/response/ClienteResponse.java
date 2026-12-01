package com.wil.gerenciamento_de_pedidos.dto.response;

import java.time.LocalDateTime;

public record ClienteResponse(
    Long id,
    String nome,
    String email,
    String telefone,
    boolean ativo,
    LocalDateTime dataCadastro
) {

}
