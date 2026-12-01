package br.com.portfolio.gestaopedidos.pedido.controller;

import br.com.portfolio.gestaopedidos.pedido.domain.Pedido;
import br.com.portfolio.gestaopedidos.pedido.dto.request.AtualizarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.request.CriarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.response.PedidoResponse;
import br.com.portfolio.gestaopedidos.pedido.service.PedidoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(path = "/api/pedidos")
public class PedidoRestController {

    private final PedidoService pedidoService;

    public PedidoRestController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id){
        var optPedido = pedidoService.obterPedido(id);
        if(optPedido.isPresent()){
            return ResponseEntity.ok(optPedido.get());
        }else{
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) String status){
        if(status != null && ! status.isBlank()){
            return pedidoService.buscarPorStatus(status);
        }

        return pedidoService.listar();
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@RequestBody CriarPedidoRequest pedidoRequest){
        var pedidoResp = pedidoService.criarPedidoDTO(pedidoRequest);
        var location = URI.create("/api/pedidos/" + pedidoResp.id());
        return ResponseEntity.created(location).body(pedidoResp);
    }

    @GetMapping("/paginacao")
    public Page<PedidoResponse> buscarPorStatusPaginado(@RequestParam String status,
                                                @RequestParam Integer numeroPagina,
                                                @RequestParam Integer tamanhoPagina){
        Pageable pageable = PageRequest.of(numeroPagina, tamanhoPagina);
        var pedidos = pedidoService.buscarPorStatusPaginado(status, pageable).getContent();
        List<PedidoResponse> pedidosResp = new ArrayList<>();
        for(Pedido p : pedidos){
            pedidosResp.add(new PedidoResponse(p.getId(),p.getNomeCliente(), p.getStatus(), p.getValorTotal(),
                    p.getDataCriacao(), pedidoService.getItensResponses(p)));
        }
        return new PageImpl<>(pedidosResp);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PedidoResponse> atualizarStatus(@PathVariable Long id, @RequestBody AtualizarPedidoRequest pedidoRequest){
        var pedidoAtualizado = pedidoService.atualizarStatus(id, pedidoRequest.status());
        if(pedidoAtualizado != null){
            return ResponseEntity.ok(pedidoAtualizado);
        }

        return null;
    }
}
