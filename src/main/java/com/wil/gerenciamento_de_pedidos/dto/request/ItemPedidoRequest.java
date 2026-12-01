package com.wil.gerenciamento_de_pedidos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ItemPedidoRequest(
    @Positive @NotBlank
    Long produtoId,
    @Positive @NotBlank 
    int quantidade
) {

}
