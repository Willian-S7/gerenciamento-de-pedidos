package com.wil.gerenciamento_de_pedidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gerenciamento_de_pedidos.dto.request.ClienteRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.ClienteResponse;
import com.wil.gerenciamento_de_pedidos.service.ClienteService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController (ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> cadastrarCliente(@RequestBody @Valid ClienteRequest request) {
        ClienteResponse cliente = clienteService.novoCliente(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cliente);
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listarClientes (){
        List<ClienteResponse> clientes = clienteService.listarClientes();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarCliente(@PathVariable Long id) {
        ClienteResponse cliente = clienteService.clienteResponsePorId(id);
        return ResponseEntity.ok(cliente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> atualizarCliente(@PathVariable Long id, @RequestBody @Valid ClienteRequest request) {
        ClienteResponse cliente = clienteService.atualizarCliente(id, request);
        return ResponseEntity.ok(cliente);
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<ClienteResponse> desativarCliente(@PathVariable Long id){
        ClienteResponse cliente = clienteService.desativarCliente(id);
        return ResponseEntity.ok(cliente);
    }
}
