package br.com.portfolio.gestaopedidos.produto.controller;

import br.com.portfolio.gestaopedidos.produto.domain.Produto;
import br.com.portfolio.gestaopedidos.produto.dto.request.CriarProdutoRequest;
import br.com.portfolio.gestaopedidos.produto.dto.response.ProdutoResponse;
import br.com.portfolio.gestaopedidos.produto.service.ProdutoService;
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
@RequestMapping(path = "/api/produtos")
public class ProdutoRestController {

    private final ProdutoService produtoService;

    public ProdutoRestController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> buscarPorId(@PathVariable Long id){
        var optProduto = produtoService.obterProduto(id);
        if(optProduto.isPresent()){
            return ResponseEntity.ok(optProduto.get());
        }else{
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) String nome){
        if(nome != null && ! nome.isBlank()){
            return produtoService.buscarPorNome(nome);
        }

        return produtoService.listar();
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@RequestBody CriarProdutoRequest produtoRequest){
        var produtoResp = produtoService.criarProduto(produtoRequest);
        var location = URI.create("/api/produtos/" + produtoResp.id());
        return ResponseEntity.created(location).body(produtoResp);
    }

    @GetMapping("/paginacao")
    public Page<ProdutoResponse> buscarPorPrecoPaginado(@RequestParam String preco,
                                                @RequestParam Integer numeroPagina,
                                                @RequestParam Integer tamanhoPagina){
        Pageable pageable = PageRequest.of(numeroPagina, tamanhoPagina);
        var precoDb = preco != null && ! preco.isBlank() ? Double.valueOf(preco) : null;
        var produtos = produtoService.buscarPorPrecoPaginado(precoDb, pageable).getContent();
        List<ProdutoResponse> produtosResp = new ArrayList<>();
        for(Produto p : produtos){
            produtosResp.add(new ProdutoResponse(p.getId(), p.getNome(), p.getPreco()));
        }
        return new PageImpl<>(produtosResp);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProdutoResponse> atualizarPreco(@PathVariable Long id,
                                                          @RequestBody CriarProdutoRequest produtoRequest){
        var produtoAtualizado = produtoService.atualizarPreco(id, produtoRequest.preco());
        if(produtoAtualizado != null){
            return ResponseEntity.ok(produtoAtualizado);
        }

        return null;
    }

}
