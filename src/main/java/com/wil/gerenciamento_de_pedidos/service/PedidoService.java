package com.wil.gerenciamento_de_pedidos.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wil.gerenciamento_de_pedidos.dto.request.ItemPedidoRequest;
import com.wil.gerenciamento_de_pedidos.dto.request.PedidoRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.ItemPedidoResponse;
import com.wil.gerenciamento_de_pedidos.dto.response.PedidoResponse;
import com.wil.gerenciamento_de_pedidos.model.Cliente;
import com.wil.gerenciamento_de_pedidos.model.ItemPedido;
import com.wil.gerenciamento_de_pedidos.model.Pedido;
import com.wil.gerenciamento_de_pedidos.model.Produto;
import com.wil.gerenciamento_de_pedidos.model.StatusPedido;
import com.wil.gerenciamento_de_pedidos.repository.PedidoRepository;
import com.wil.gerenciamento_de_pedidos.repository.ProdutoRepository;

import jakarta.transaction.Transactional;

@Service 
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ClienteService clienteService, ProdutoService produtoService, ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoService = produtoService;
        this.clienteService = clienteService;
        this.produtoRepository = produtoRepository;
    }

    public PedidoResponse pedidoDTO(Pedido pedido) {
        List<ItemPedidoResponse> itemPedidoDTO = pedido.getItens().stream().map(item -> itemDTO(item)).toList();
        
        PedidoResponse dto = new PedidoResponse(
            pedido.getId(), pedido.getCliente().getId(), 
            pedido.getCliente().getNome(), pedido.getStatus(), 
            pedido.getDataCriacao(), pedido.getValorTotal(), 
            itemPedidoDTO
        );
        return dto;
    }

    public ItemPedidoResponse itemDTO(ItemPedido item) {
        ItemPedidoResponse dto = new ItemPedidoResponse(
            item.getProduto().getId(), item.getProduto().getNome(), item.getQuantidade(),
            item.getPrecoUnitario(), item.getSubtotal()
        );
        return dto;
    }

    public ItemPedido itemPedidoMetodo(ItemPedidoRequest item, Pedido pedido) {
        ItemPedido itemPedido = new ItemPedido();
        Produto produto = produtoService.buscarProduto(item.produtoId());

        if(item.quantidade() > produto.getQuantidadeEstoque()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente");
        }

        if (!produto.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto inativo");        
        }

        BigDecimal subTotal = produto.getPreco().multiply(BigDecimal.valueOf(item.quantidade()));

        itemPedido.setPedido(pedido);
        itemPedido.setProduto(produto);
        itemPedido.setQuantidade(item.quantidade());
        itemPedido.setPrecoUnitario(produto.getPreco());
        itemPedido.setSubtotal(subTotal);

        return itemPedido;
    }

    @Transactional 
    public PedidoResponse criarPedido(PedidoRequest request) {
        Pedido pedido = new Pedido();
        Cliente cliente = clienteService.buscarCliente(request.clienteId());

        List<ItemPedido> itensPedidos = request.itens().stream().map(item -> itemPedidoMetodo(item, pedido)).toList();

        if (!cliente.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cliente inativo");
        }

        BigDecimal valorTotal = itensPedidos.stream().map(subTotal -> subTotal.getSubtotal()).reduce(BigDecimal.ZERO, (total, valor) -> total.add(valor));

        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setDataCriacao(LocalDateTime.now());
        pedido.setValorTotal(valorTotal);
        pedido.setItens(itensPedidos);
        pedidoRepository.save(pedido);

        return pedidoDTO(pedido);
    }

    public List<PedidoResponse> listarPedidos() {
        return pedidoRepository.findAll().stream().map(pedido -> pedidoDTO(pedido)).toList();
    }

    public Pedido buscarPedido(Long id) {
        return pedidoRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    }

    public PedidoResponse pedidoResponsePorId(Long id) {
        Pedido pedido = buscarPedido(id);
        return pedidoDTO(pedido);
    }

    @Transactional 
    public PedidoResponse aprovarPedido(Long id) {
        Pedido pedido = buscarPedido(id);

        List<ItemPedido> itens = pedido.getItens();

        List<Long> produtoIds = pedido.getItens().stream().map(item -> item.getProduto().getId())
                                .distinct().sorted().toList();

        Map<Long, Produto> produtosLock = new HashMap<>();

        if(pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas pedidos pendentes podem ser aprovados");
        }

        for (Long idProduto : produtoIds) {
            Produto produto = produtoRepository.buscarProdutoComLock(idProduto).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

            produtosLock.put(idProduto, produto);
        }

        for (ItemPedido item : itens) {
            Produto produto = produtosLock.get(item.getProduto().getId());
            
            if (item.getQuantidade() > produto.getQuantidadeEstoque()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente");
            }

            produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - item.getQuantidade());
        }

        pedido.setStatus(StatusPedido.APROVADO);

        return pedidoDTO(pedido);
    }

    @Transactional 
    public PedidoResponse CancelarPedido(Long id) {
        Pedido pedido = buscarPedido(id);
        if(pedido.getStatus() == StatusPedido.FINALIZADO || pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pedido não pode ser cancelado");
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        return pedidoDTO(pedido);
    }

    @Transactional 
    public PedidoResponse finalizarPedido(Long id) {
        Pedido pedido = buscarPedido(id);
        if(pedido.getStatus() != StatusPedido.APROVADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas pedidos aprovados podem ser finalizados");
        }

        pedido.setStatus(StatusPedido.FINALIZADO);
        return pedidoDTO(pedido);
    }
}
