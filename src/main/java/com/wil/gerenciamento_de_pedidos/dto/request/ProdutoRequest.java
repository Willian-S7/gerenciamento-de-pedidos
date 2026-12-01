package com.wil.gerenciamento_de_pedidos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProdutoRequest(
    @NotBlank 
    String nome,
    @NotBlank 
    String descricao,
    @NotNull
    BigDecimal preco,
    @PositiveOrZero @NotBlank
    int quantidadeEstoque
) {

}
