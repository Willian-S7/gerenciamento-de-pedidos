package com.wil.gerenciamento_de_pedidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wil.gerenciamento_de_pedidos.dto.request.ProdutoRequest;
import com.wil.gerenciamento_de_pedidos.dto.response.ProdutoResponse;
import com.wil.gerenciamento_de_pedidos.service.ProdutoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping ("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping 
    public ResponseEntity<ProdutoResponse> cadastrarProduto(@RequestBody @Valid ProdutoRequest request) {
        ProdutoResponse produto = produtoService.novoProduto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(produto);
    } 

    @GetMapping
    public ResponseEntity<List<ProdutoResponse>> listarProdutos(){
        List<ProdutoResponse> produtos = produtoService.listarProdutos();
        return ResponseEntity.ok(produtos);
    }

    @GetMapping ("/{id}")
    public ResponseEntity<ProdutoResponse> buscarProduto(@PathVariable Long id) {
        ProdutoResponse produto = produtoService.produtoResponsePorId(id);
        return ResponseEntity.ok(produto);
    }

    @GetMapping ("/estoque-baixo")
    public ResponseEntity<List<ProdutoResponse>> consultarEstoqueBaixo(@RequestParam @Valid int quantidadeMinima) {
        List<ProdutoResponse> produtos = produtoService.listarProdutosComEstoqueBaixo(quantidadeMinima);
        return ResponseEntity.ok(produtos);
    }

    @PutMapping ("/{id}")
    public ResponseEntity<ProdutoResponse> atualizarProduto(@PathVariable Long id, @RequestBody @Valid ProdutoRequest request) {
        ProdutoResponse produto = produtoService.atualizarProduto(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(produto);
    }
}
