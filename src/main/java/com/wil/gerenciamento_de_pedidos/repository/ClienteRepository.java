package com.wil.gerenciamento_de_pedidos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wil.gerenciamento_de_pedidos.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long>{

    boolean existsByEmailIgnoreCase(String email);
}
