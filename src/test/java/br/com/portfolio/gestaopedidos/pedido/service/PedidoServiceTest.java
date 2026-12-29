package br.com.portfolio.gestaopedidos.pedido.service;

import br.com.portfolio.gestaopedidos.exception.ProdutoDuplicadoNoPedidoException;
import br.com.portfolio.gestaopedidos.exception.ProdutoNaoEncontradoException;
import br.com.portfolio.gestaopedidos.exception.QuantidadeInvalidaProdutosException;
import br.com.portfolio.gestaopedidos.pedido.domain.Pedido;
import br.com.portfolio.gestaopedidos.pedido.dto.request.CriarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.request.ItemPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.repository.PedidoRepository;
import br.com.portfolio.gestaopedidos.pedido.service.PedidoService;
import br.com.portfolio.gestaopedidos.produto.domain.Produto;
import br.com.portfolio.gestaopedidos.produto.repository.ProdutoRepository;
import org.hibernate.mapping.Any;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private PedidoRepository pedidoRepository;

    private PedidoService pedidoService;

    @Captor
    private ArgumentCaptor<Pedido> pedidoCaptor;

    private Clock clock;

    @BeforeEach
    public void prepararService(){
        clock = Clock.fixed(Instant.parse("2026-12-23T12:00:00Z"), ZoneOffset.UTC);
        pedidoService = new PedidoService(clock, produtoRepository, pedidoRepository);
    }

    @Test
    public void criarPedidoQuandoValido(){
            var idProduto1 = 1L;
            var idProduto2 = 2L;
            List<Produto> produtos = new ArrayList<>();
            var produto1 = new Produto();
            produto1.setId(idProduto1);
            produto1.setNome("Notebook");
            produto1.setPreco(new BigDecimal("2000.90"));
            produtos.add(produto1);
            var produto2 = new Produto();
            produto2.setId(idProduto2);
            produto2.setNome("Geladeira");
            produto2.setPreco(new BigDecimal("3000.00"));
            produtos.add(produto2);

            List<ItemPedidoRequest> itens = new ArrayList<>();
            itens.add(new ItemPedidoRequest(idProduto1, 2));
            itens.add(new ItemPedidoRequest(idProduto2, 4));
            var pedidoRequest = new CriarPedidoRequest(1L, "Paulo", itens);
            Set<Long> idsProdutos = Set.of(idProduto1, idProduto2);
            when(produtoRepository.findAllById(idsProdutos))
                    .thenReturn(produtos);

            when(pedidoRepository.save(any(Pedido.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            Assertions.assertDoesNotThrow(() -> pedidoService.criarPedidoDTO(pedidoRequest));

            verify(pedidoRepository, times(1)).save(pedidoCaptor.capture());
            var pedido = pedidoCaptor.getValue();
            Assertions.assertEquals("Paulo", pedido.getNomeCliente());
            Assertions.assertEquals(2, pedido.getItens().size());
            for (var item : pedido.getItens()){
                Assertions.assertNotNull(item.getProduto());
                Assertions.assertNotNull(item.getQuantidade());
                Assertions.assertTrue(item.getQuantidade() > 0);
                if(item.getProduto().getId() == 1L) {
                    Assertions.assertEquals(2, item.getQuantidade());
                }
                if(item.getProduto().getId() == 2L) {
                    Assertions.assertEquals(4, item.getQuantidade());
                }
            }

            Assertions.assertEquals(
                    0,
                    pedido.getValorTotal().compareTo(new BigDecimal("16001.80"))
            );
            Assertions.assertEquals("RECEBIDO", pedido.getStatus());
            Assertions.assertEquals(LocalDateTime.now(clock), pedido.getDataCriacao());

    }

    @Test
    public void erroAoCriarPedidoComProdutoInexistente(){
        //Arrange
        var idProduto1 = 1L;
        var idProduto2 = 3L;
        List<Produto> produtos = new ArrayList<>();
        var produto1 = new Produto();
        produto1.setId(idProduto1);
        produto1.setNome("Notebook");
        produto1.setPreco(new BigDecimal("2000.90"));
        produtos.add(produto1);

        List<ItemPedidoRequest> itens = new ArrayList<>();
        itens.add(new ItemPedidoRequest(idProduto1, 2));
        itens.add(new ItemPedidoRequest(idProduto2, 4));
        var pedidoRequest = new CriarPedidoRequest(1L, "Paulo", itens);
        Set<Long> idsProdutosReq = Set.of(idProduto1, idProduto2);
        when(produtoRepository.findAllById(idsProdutosReq))
                .thenReturn(produtos);

        //Act e Assert
        Assertions.assertThrows(ProdutoNaoEncontradoException.class,
                () -> pedidoService.criarPedidoDTO(pedidoRequest));

        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    public void erroAoCriarPedidoComProdutoDuplicado(){
        //Arrange
        var idProduto1 = 1L;
        var idProduto2 = 2L;
        List<ItemPedidoRequest> itens = new ArrayList<>();
        itens.add(new ItemPedidoRequest(idProduto1, 2));
        itens.add(new ItemPedidoRequest(idProduto2, 3));
        itens.add(new ItemPedidoRequest(idProduto1, 1));
        var pedidoRequest = new CriarPedidoRequest(1L, "Paulo", itens);

        //Act e Assert
        Assertions.assertThrows(ProdutoDuplicadoNoPedidoException.class,
                () -> pedidoService.criarPedidoDTO(pedidoRequest));

        verify(pedidoRepository, never()).save(any(Pedido.class));
    }


}
