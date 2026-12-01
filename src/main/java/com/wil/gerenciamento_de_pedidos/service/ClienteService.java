package com.wil.gerenciamento_de_pedidos.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wil.gerenciamento_de_pedidos.dto.request.ClienteRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.ClienteResponse;
import com.wil.gerenciamento_de_pedidos.model.Cliente;
import com.wil.gerenciamento_de_pedidos.repository.ClienteRepository;

import jakarta.transaction.Transactional;

@Service 
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public ClienteResponse toDTO(Cliente cliente) {
        ClienteResponse dto = new ClienteResponse(
            cliente.getId(), cliente.getNome(), cliente.getEmail(), cliente.getTelefone(), cliente.isAtivo(), cliente.getDataCadastro()
        );
        return dto;
    }

    @Transactional 
    public ClienteResponse novoCliente(ClienteRequest request) {
        Cliente cliente = new Cliente();

        if(clienteRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        cliente.setNome(request.nome());
        cliente.setEmail(request.email());
        cliente.setTelefone(request.telefone());
        cliente.setAtivo(true);
        cliente.setDataCadastro(LocalDateTime.now());
        clienteRepository.save(cliente);
        return toDTO(cliente);
    }

    public Cliente buscarCliente(Long id) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));
        return cliente;
    }

    public ClienteResponse clienteResponsePorId(Long id){
        Cliente cliente = buscarCliente(id);
        return toDTO(cliente);
    }

    public List<ClienteResponse> listarClientes(){
        List<ClienteResponse> clientes = clienteRepository.findAll().stream().map(cliente -> toDTO(cliente)).toList();
        return clientes;
    }


    @Transactional 
    public ClienteResponse atualizarCliente(Long id, ClienteRequest request) {
        
        if(clienteRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Cliente cliente = buscarCliente(id);
        cliente.setNome(request.nome());
        cliente.setEmail(request.email());
        cliente.setTelefone(request.telefone());
        clienteRepository.save(cliente);
        return toDTO(cliente);
    }

    @Transactional 
    public ClienteResponse desativarCliente(Long id) {
        Cliente cliente = buscarCliente(id);
        cliente.setAtivo(!cliente.isAtivo());
        clienteRepository.save(cliente);
        return toDTO(cliente);
    }
}
