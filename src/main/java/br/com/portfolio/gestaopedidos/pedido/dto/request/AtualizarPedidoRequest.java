package br.com.portfolio.gestaopedidos.pedido.dto.request;

import java.util.List;

public record AtualizarPedidoRequest(String nomeCliente, String status, List<ItemPedidoRequest> itens) {
}
