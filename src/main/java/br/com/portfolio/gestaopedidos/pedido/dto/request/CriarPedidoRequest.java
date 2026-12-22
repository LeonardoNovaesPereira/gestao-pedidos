package br.com.portfolio.gestaopedidos.pedido.dto.request;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CriarPedidoRequest(

        @NotNull(message = "O campo clienteId é obrigatório")
        @Positive(message = "O campo clienteId deve ser maior que zero.")
        Long clienteId,

        String nomeCliente,

        @NotEmpty(message = "O campo itens não pode ser vazio")
        List<@NotNull @Valid ItemPedidoRequest> itens

) {
}
