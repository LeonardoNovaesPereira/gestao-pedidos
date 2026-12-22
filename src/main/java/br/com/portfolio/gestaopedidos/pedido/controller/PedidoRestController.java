package br.com.portfolio.gestaopedidos.pedido.controller;

import br.com.portfolio.gestaopedidos.pedido.dto.request.AtualizarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.request.CriarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.response.PedidoResponse;
import br.com.portfolio.gestaopedidos.pedido.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody CriarPedidoRequest pedidoRequest){
        var pedidoResp = pedidoService.criarPedidoDTO(pedidoRequest);
        var location = URI.create("/api/pedidos/" + pedidoResp.id());
        return ResponseEntity.created(location).body(pedidoResp);
    }

    @GetMapping("/paginacao")
    public Page<PedidoResponse> buscarPorStatusPaginado(@RequestParam String status,
                                                @RequestParam(defaultValue = "0") Integer numeroPagina,
                                                @RequestParam(defaultValue = "10") Integer tamanhoPagina){
        Pageable pageable = PageRequest.of(numeroPagina, tamanhoPagina);
        return pedidoService.buscarPorStatusPaginado(status, pageable);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PedidoResponse> atualizarStatus(@PathVariable Long id,
                                                          @RequestBody AtualizarPedidoRequest pedidoRequest){
        var pedidoAtualizado = pedidoService.atualizarStatus(id, pedidoRequest.status());
        if(pedidoAtualizado != null){
            return ResponseEntity.ok(pedidoAtualizado);
        }

        return ResponseEntity.notFound().build();
    }
}
