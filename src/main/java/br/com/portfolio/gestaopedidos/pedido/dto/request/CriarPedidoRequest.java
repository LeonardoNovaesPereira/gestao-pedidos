package br.com.portfolio.gestaopedidos.pedido.dto.request;

import java.util.List;

public record CriarPedidoRequest(String nomeCliente, List<ItemPedidoRequest> itens) {
}
