package com.wil.gerenciamento_de_pedidos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.wil.gerenciamento_de_pedidos.model.StatusPedido;

public record PedidoResponse(
    Long id,
    Long clienteId,
    String clienteNome,
    StatusPedido status,
    LocalDateTime dataCriacao,
    BigDecimal valorTotal,
    List<ItemPedidoResponse> itens
) {

}
