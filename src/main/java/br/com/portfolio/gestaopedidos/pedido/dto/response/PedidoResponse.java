package br.com.portfolio.gestaopedidos.pedido.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, String nomeCliente, String status, BigDecimal valorTotal, LocalDateTime dataCriacao
        , List<ItemPedidoResponse> itens) {
}
