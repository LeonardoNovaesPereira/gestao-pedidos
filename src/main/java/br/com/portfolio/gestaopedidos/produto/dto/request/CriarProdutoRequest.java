package br.com.portfolio.gestaopedidos.produto.dto.request;

import java.math.BigDecimal;

public record CriarProdutoRequest(String nome, BigDecimal preco) {
}
