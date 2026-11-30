package br.com.portfolio.gestaopedidos.pedido.dto.response;

import java.math.BigDecimal;

public record ItemPedidoResponse(Long idProduto, Integer quantidade, BigDecimal precoUnitario) {
}
