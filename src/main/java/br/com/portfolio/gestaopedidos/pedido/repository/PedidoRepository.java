package br.com.portfolio.gestaopedidos.pedido.repository;

import br.com.portfolio.gestaopedidos.pedido.domain.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido,Long> {

    List<Pedido> findByStatus(String status);
    Page<Pedido> findByStatus(String status, Pageable pageable);

    @Query("SELECT DISTINCT p FROM Pedido p " +
            "LEFT JOIN FETCH p.itens i " +
            "LEFT JOIN FETCH i.produto " +
            "WHERE p.id = :id")
    Optional<Pedido> buscarComItensEProdutos(@Param("id") Long id);
}
