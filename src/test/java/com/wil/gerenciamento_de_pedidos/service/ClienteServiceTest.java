package com.wil.gerenciamento_de_pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.wil.gerenciamento_de_pedidos.dto.request.ClienteRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.ClienteResponse;
import com.wil.gerenciamento_de_pedidos.model.Cliente;
import com.wil.gerenciamento_de_pedidos.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
public class ClienteServiceTest {

    @Mock 
    private ClienteRepository clienteRepository;

    @InjectMocks 
    private ClienteService clienteService;

    @Test
    void criarClienteTest() {

        ClienteRequest request = new ClienteRequest("João", "joao@example.com", "123456789");

        when(clienteRepository.save(any(Cliente.class))).thenAnswer(cliente -> cliente.getArgument(0));

        ClienteResponse response = clienteService.novoCliente(request);

        assertEquals("João", response.nome());

        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    void atualizarClienteTest() {
        Long id = 1L;
        ClienteRequest request = new ClienteRequest("Pedro", "pedro@example.com", "987654321");

        when(clienteRepository.findById(id)).thenReturn(Optional.of(new Cliente()));

        when(clienteRepository.save(any(Cliente.class))).thenAnswer(cliente -> cliente.getArgument(0));

        ClienteResponse response =clienteService.atualizarCliente(id, request);

        assertEquals("Pedro", response.nome());

        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    void desativarClienteTest() {
        Cliente cliente = new Cliente();
        cliente.setAtivo(true);
        cliente.setId(1L);

        when(clienteRepository.findById(cliente.getId())).thenReturn(Optional.of(cliente));

        when(clienteRepository.save(any(Cliente.class))).thenAnswer(cli -> cli.getArgument(0));

        clienteService.desativarCliente(cliente.getId());

        assertEquals(false, clienteService.buscarCliente(cliente.getId()).isAtivo());
    }

    @Test 
    void criarClienteEmailDuplicadoTest() {
        ClienteRequest request = new ClienteRequest("João", "joao@example.com", "123456789");

        when(clienteRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        try {
            clienteService.novoCliente(request);
        } catch (Exception e) {
            assertEquals("E-mail já cadastrado", e.getMessage());
        }
    }
}
