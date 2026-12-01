package com.wil.gerenciamento_de_pedidos.dto.response;

import java.math.BigDecimal;

public record ItemPedidoResponse(
    Long produtoId,
    String nomeProduto,
    int quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal
) {

}
