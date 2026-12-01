package br.com.portfolio.gestaopedidos.produto.repository;

import br.com.portfolio.gestaopedidos.produto.domain.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Page<Produto> findByPreco(BigDecimal preco, Pageable pageable);

    @Query(value = "SELECT * FROM Produto " +
            " WHERE id IN (:idsProduto)", nativeQuery = true)
    List<Produto> buscarPorIdentificadores(@Param("idsProduto") Collection<Long> idsProduto);
}
