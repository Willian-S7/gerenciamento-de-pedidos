package com.wil.gerenciamento_de_pedidos;

import org.springframework.boot.SpringApplication;

public class TestGerenciamentoDePedidosApplication {

	public static void main(String[] args) {
		SpringApplication.from(GerenciamentoDePedidosApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
