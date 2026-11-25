package br.com.portfolio.gestaopedidos.pedido.controller;

import br.com.portfolio.gestaopedidos.pedido.dto.request.CriarPedidoRequest;
import br.com.portfolio.gestaopedidos.pedido.dto.response.PedidoResponse;
import br.com.portfolio.gestaopedidos.pedido.service.PedidoService;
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
            return pedidoService.listarPorStatus(status);
        }

        return pedidoService.listar();
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@RequestBody CriarPedidoRequest pedidoRequest){
        var pedidoResp = pedidoService.criarPedidoDTO(pedidoRequest);
        var location = URI.create("/api/pedidos/" + pedidoResp.id());
        return ResponseEntity.created(location).body(pedidoResp);
    }
}
