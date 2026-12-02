package com.wil.gerenciamento_de_pedidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gerenciamento_de_pedidos.dto.request.PedidoRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.PedidoResponse;
import com.wil.gerenciamento_de_pedidos.service.PedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping ("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService  = pedidoService;
    }

    @PostMapping 
    public ResponseEntity<PedidoResponse> criarPedido(@RequestBody @Valid PedidoRequest request) {
        PedidoResponse pedido = pedidoService.criarPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listarPedidos() {
        List<PedidoResponse> pedidos = pedidoService.listarPedidos();
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping ("/{id}")
    public ResponseEntity<PedidoResponse> consultarPedido(@PathVariable Long id) {
        PedidoResponse pedido = pedidoService.pedidoResponsePorId(id);
        return ResponseEntity.ok(pedido);
    }

    @PatchMapping("/{id}/aprovar")
    public ResponseEntity<PedidoResponse> aprovarPedido(@PathVariable Long id) {
        PedidoResponse pedido = pedidoService.aprovarPedido(id);
        return ResponseEntity.ok(pedido);
    }

    @PatchMapping ("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelarPedido(@PathVariable Long id) {
        PedidoResponse pedido = pedidoService.CancelarPedido(id);
        return ResponseEntity.ok(pedido);
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<PedidoResponse> finalizarPedido(@PathVariable Long id) {
        PedidoResponse pedido = pedidoService.finalizarPedido(id);
        return ResponseEntity.ok(pedido);
    }
}
