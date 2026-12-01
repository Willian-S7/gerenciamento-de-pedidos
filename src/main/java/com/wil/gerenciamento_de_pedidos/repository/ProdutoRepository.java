package com.wil.gerenciamento_de_pedidos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wil.gerenciamento_de_pedidos.model.Produto;

import jakarta.persistence.LockModeType;

public interface ProdutoRepository extends JpaRepository<Produto, Long>{

    List<Produto> findByQuantidadeEstoqueLessThanEqual(int quantidadeMinima);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query ("SELECT prod FROM Produto prod WHERE prod.id = :id")
    Optional<Produto> buscarProdutoComLock(@Param("id") Long id);

}
