package com.wil.gerenciamento_de_pedidos.service;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.wil.gerenciamento_de_pedidos.dto.request.ItemPedidoRequest;
import com.wil.gerenciamento_de_pedidos.dto.request.PedidoRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.PedidoResponse;
import com.wil.gerenciamento_de_pedidos.model.Cliente;
import com.wil.gerenciamento_de_pedidos.model.Pedido;
import com.wil.gerenciamento_de_pedidos.model.Produto;
import com.wil.gerenciamento_de_pedidos.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;
    
    @Mock
    private ClienteService clienteService;

    @Mock
    private ProdutoService produtoService;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void criarPedidoTest() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("João");
        cliente.setAtivo(true);

        Produto produto = new Produto();
        produto.setId(1L);
        produto.setNome("Notebook");
        produto.setPreco(new BigDecimal("3000.00"));
        produto.setQuantidadeEstoque(10);
        produto.setAtivo(true);

        ItemPedidoRequest itemPedidoRequest = new ItemPedidoRequest(10L, 2);

        PedidoRequest pedidoRequest = new PedidoRequest(1L, List.of(itemPedidoRequest));

        when(clienteService.buscarCliente(1L)).thenReturn(cliente);

        when(produtoService.buscarProduto(10L)).thenReturn(produto);
        
        PedidoResponse response = pedidoService.criarPedido(pedidoRequest);

        assertEquals(new BigDecimal("6000.00"), response.valorTotal());

        verify(pedidoRepository, times(1)).save(any(Pedido.class));
    }

    @Test 
    void criarPedidoComClienteInativoTest() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("João");
        cliente.setAtivo(false);

        PedidoRequest pedidoRequest = new PedidoRequest(1L, List.of(new ItemPedidoRequest(10L, 2)));

        when(clienteService.buscarCliente(1L)).thenReturn(cliente);

        try {
            pedidoService.criarPedido(pedidoRequest);
        } catch (IllegalArgumentException e) {
            assertEquals("Cliente inativo", e.getMessage());
        }

        verify(pedidoRepository, times(0)).save(any(Pedido.class));
    }

    @Test
    void criarPedidoComProdutoInativoTest() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("João");
        cliente.setAtivo(true);

        Produto produto = new Produto();
        produto.setId(10L);
        produto.setNome("Notebook");
        produto.setPreco(new BigDecimal("3000.00"));
        produto.setQuantidadeEstoque(10);
        produto.setAtivo(false);

        PedidoRequest pedidoRequest = new PedidoRequest(1L, List.of(new ItemPedidoRequest(10L, 2)));

        when(clienteService.buscarCliente(1L)).thenReturn(cliente);
        when(produtoService.buscarProduto(10L)).thenReturn(produto);

        try {
            pedidoService.criarPedido(pedidoRequest);
        } catch (IllegalArgumentException e) {
            assertEquals("Produto inativo", e.getMessage());
        }

        verify(pedidoRepository, times(0)).save(any(Pedido.class));
    }

    @Test
    void criarPedidoComQuantidadeMaiorQueEstoqueTest() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("João");
        cliente.setAtivo(true);

        Produto produto = new Produto();
        produto.setId(10L);
        produto.setNome("Notebook");
        produto.setPreco(new BigDecimal("3000.00"));
        produto.setQuantidadeEstoque(1);
        produto.setAtivo(true);

        PedidoRequest pedidoRequest = new PedidoRequest(1L, List.of(new ItemPedidoRequest(10L, 2)));

        when(clienteService.buscarCliente(1L)).thenReturn(cliente);
        when(produtoService.buscarProduto(10L)).thenReturn(produto);

        try {
            pedidoService.criarPedido(pedidoRequest);
        } catch (IllegalArgumentException e) {
            assertEquals("Quantidade solicitada maior que estoque disponível", e.getMessage());
        }

        verify(pedidoRepository, times(0)).save(any(Pedido.class));
    }

}
