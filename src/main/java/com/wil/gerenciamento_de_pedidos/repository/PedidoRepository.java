package com.wil.gerenciamento_de_pedidos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wil.gerenciamento_de_pedidos.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long>{

}
