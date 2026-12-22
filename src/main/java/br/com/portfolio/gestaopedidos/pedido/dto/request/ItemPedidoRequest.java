package br.com.portfolio.gestaopedidos.pedido.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoRequest(
        @NotNull(message = "O campo idProduto é obrigatório")
        @Positive(message = "O campo idProduto deve ser maior que zero.")
        Long idProduto,
        @NotNull(message = "O campo quantidade é obrigatório")
        @Positive(message = "O campo quantidade deve ser maior que zero.")
        Integer quantidade
) {
}
