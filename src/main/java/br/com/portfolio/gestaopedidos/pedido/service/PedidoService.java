package br.com.portfolio.gestaopedidos.pedido.service;

import br.com.portfolio.gestaopedidos.exception.ProdutoDuplicadoNoPedidoException;
import br.com.portfolio.gestaopedidos.exception.ProdutoNaoEncontradoException;
import br.com.portfolio.gestaopedidos.exception.QuantidadeInvalidaProdutosException;
import br.com.portfolio.gestaopedidos.pedido.domain.ItemPedido;
import br.com.portfolio.gestaopedidos.pedido.domain.Pedido;
import br.com.portfolio.gestaopedidos.pedido.dto.request.CriarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.response.ItemPedidoResponse;
import br.com.portfolio.gestaopedidos.pedido.dto.response.PedidoResponse;
import br.com.portfolio.gestaopedidos.pedido.repository.PedidoRepository;
import br.com.portfolio.gestaopedidos.produto.domain.Produto;
import br.com.portfolio.gestaopedidos.produto.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PedidoService {

    private final Clock clock;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoService(Clock clock, ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
        this.clock = clock;
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public PedidoResponse criarPedidoDTO(CriarPedidoRequest pedidoRequest){
        Map<Long, Integer> produtos = new HashMap<>();
        pedidoRequest.itens().forEach(i -> {
                    if (produtos.putIfAbsent(i.idProduto(), i.quantidade()) != null) {
                        throw new ProdutoDuplicadoNoPedidoException(
                                "Não é permitido adicionar o mesmo produto mais de uma vez ao pedido."
                        );
                    }
                });
        var pedidoSalvo = criarPedido(produtos, pedidoRequest.nomeCliente());
        return getResponse(pedidoSalvo);
    }

    private PedidoResponse getResponse(Pedido pedidoSalvo) {
        return new PedidoResponse(pedidoSalvo.getId(), pedidoSalvo.getNomeCliente(),
                pedidoSalvo.getStatus(), pedidoSalvo.getValorTotal(), pedidoSalvo.getDataCriacao(),
                getItensResponses(pedidoSalvo));
    }

    public List<ItemPedidoResponse> getItensResponses(Pedido pedidoSalvo) {
        List<ItemPedidoResponse> itensResponse = new ArrayList<>();
        pedidoSalvo.getItens().forEach(i -> itensResponse.add(
                new ItemPedidoResponse(i.getProduto().getId(), i.getQuantidade(), i.getPrecoUnitario())
        ));
        return itensResponse;
    }

    public Pedido criarPedido(Map<Long, Integer> produtos, String nomeCliente){
        var produtosExistentes = produtoRepository.findAllById(produtos.keySet());

        if (produtosExistentes.size() != produtos.keySet().size()) {
            throw new ProdutoNaoEncontradoException("Um ou mais produtos não foram encontrados.");
        }

        var pedido = new Pedido();
        for (Produto produto : produtosExistentes){
            var qtdeProdutos = produtos.get(produto.getId());
            if (qtdeProdutos == null || qtdeProdutos <= 0) {
                throw new QuantidadeInvalidaProdutosException("Um ou mais produtos não possuem quantidade válida");
            }

            var item = new ItemPedido();
            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());
            item.setQuantidade(qtdeProdutos);
            pedido.adicionarItem(item);
        }

        pedido.setDataCriacao(LocalDateTime.now(clock));
        pedido.setNomeCliente(nomeCliente);
        pedido.setValorTotal(calcularValorTotal(pedido));
        pedido.setStatus("RECEBIDO");
        return pedidoRepository.save(pedido);
    }

    private BigDecimal calcularValorTotal(Pedido pedido){
        List<BigDecimal> valorTotalItens = new ArrayList<>();
        for(ItemPedido item : pedido.getItens()){
            var valorTotalItem =  item.getPrecoUnitario()
                    .multiply(BigDecimal.valueOf(item.getQuantidade().longValue()));
            valorTotalItens.add(valorTotalItem);
        }
        return valorTotalItens.stream().reduce((a,b) -> a.add(b)).orElse(BigDecimal.ZERO);
    }

    @Transactional
    public PedidoResponse atualizarStatus(Long idPedido, String status){
        var optPedido = pedidoRepository.findById(idPedido);
        if(optPedido.isPresent()){
            var pedido = optPedido.get();
            pedido.setStatus(status);
            return getResponse(pedido);
        }
        return null;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(){
        var pedidos = pedidoRepository.findAll();
        List<PedidoResponse> pedidosResp = new ArrayList<>();
        pedidos.forEach(p -> pedidosResp.add(getResponse(p)));
        return pedidosResp;
    }

    @Transactional(readOnly = true)
    public Optional<PedidoResponse> obterPedido(Long id){
        var optPedido = pedidoRepository.buscarComItensEProdutos(id);
        PedidoResponse pedidoResp = null;
        if(optPedido.isPresent()) {
            var pedido = optPedido.get();
            pedidoResp = getResponse(pedido);
        }
        return Optional.ofNullable(pedidoResp);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> buscarPorStatus(String status){
        return pedidoRepository.findByStatus(status)
                .stream()
                .map(p -> getResponse(p))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> buscarPorStatusPaginado(String status, Pageable pageable) {
        return pedidoRepository.findByStatus(status, pageable)
                .map(p -> getResponse(p));
    }
}
