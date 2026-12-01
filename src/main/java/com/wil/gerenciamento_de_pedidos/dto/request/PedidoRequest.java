package com.wil.gerenciamento_de_pedidos.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequest(
    @Positive @NotBlank
    Long clienteId,

    @NotNull 
    List<ItemPedidoRequest> itens
) {

}
