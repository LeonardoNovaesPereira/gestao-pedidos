package br.com.portfolio.gestaopedidos.produto.dto.response;

import java.math.BigDecimal;

public record ProdutoResponse(Long id, String nome, BigDecimal preco) {
}
