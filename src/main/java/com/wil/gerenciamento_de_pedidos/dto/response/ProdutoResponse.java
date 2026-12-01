package com.wil.gerenciamento_de_pedidos.dto.response;

import java.math.BigDecimal;

public record ProdutoResponse(
    Long id,
    String nome,
    String descricao,
    BigDecimal preco,
    int quantidadeEstoque,
    boolean ativo
) {

}
