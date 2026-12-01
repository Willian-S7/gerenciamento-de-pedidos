package com.wil.gerenciamento_de_pedidos.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wil.gerenciamento_de_pedidos.dto.request.ProdutoRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.ProdutoResponse;
import com.wil.gerenciamento_de_pedidos.model.Produto;
import com.wil.gerenciamento_de_pedidos.repository.ProdutoRepository;

import jakarta.transaction.Transactional;

@Service 
public class ProdutoService {

    private ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public ProdutoResponse toDTO(Produto produto) {
        ProdutoResponse dto = new ProdutoResponse(
            produto.getId(),
            produto.getNome(),
            produto.getDescricao(),
            produto.getPreco(),
            produto.getQuantidadeEstoque(),
            produto.isAtivo()
        );
        return dto;
    }

    @Transactional 
    public ProdutoResponse novoProduto(ProdutoRequest request) {
        Produto produto = new Produto();

        if (request.quantidadeEstoque() < 0 || request.preco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "estoque ou preço invalidos");
        }

        produto.setNome(request.nome());
        produto.setDescricao(request.descricao());
        produto.setPreco(request.preco());
        produto.setQuantidadeEstoque(request.quantidadeEstoque());
        produto.setAtivo(true);
        produtoRepository.save(produto);

        return toDTO(produto);
    }

    public Produto buscarProduto(Long id) {
        return produtoRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    public ProdutoResponse produtoResponsePorId(Long id) {
        Produto produto =  buscarProduto(id);
        return toDTO(produto);
    }

    public List<ProdutoResponse> listarProdutos(){
        List<ProdutoResponse> produtos = produtoRepository.findAll().stream().map(produto -> toDTO(produto)).toList();
        return produtos;
    }

    public List<ProdutoResponse> listarProdutosComEstoqueBaixo(int quantidadeMinima) {
        List<ProdutoResponse> produtos = produtoRepository.findByQuantidadeEstoqueLessThanEqual(quantidadeMinima).stream().map(produto -> toDTO(produto)).toList();
        return produtos;
    }

    @Transactional 
    public ProdutoResponse atualizarProduto(Long id, ProdutoRequest request) {
        Produto produto = buscarProduto(id);

        if (request.quantidadeEstoque() < 0 || request.preco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "estoque ou preço invalidos");
        }

        produto.setNome(request.nome());
        produto.setDescricao(request.descricao());
        produto.setPreco(request.preco());
        produto.setQuantidadeEstoque(request.quantidadeEstoque());
        produtoRepository.save(produto);
        return toDTO(produto);
    }

    @Transactional
    public ProdutoResponse desativarProduto(Long id){
        Produto produto = buscarProduto(id);
        produto.setAtivo(!produto.isAtivo());
        produtoRepository.save(produto);
        return toDTO(produto);
    }
}
