package br.com.portfolio.gestaopedidos.produto.service;

import br.com.portfolio.gestaopedidos.produto.domain.Produto;
import br.com.portfolio.gestaopedidos.produto.dto.request.CriarProdutoRequest;
import br.com.portfolio.gestaopedidos.produto.dto.response.ProdutoResponse;
import br.com.portfolio.gestaopedidos.produto.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public ProdutoResponse criarProduto(CriarProdutoRequest produtoRequest){
        var produto = new Produto();
        produto.setNome(produtoRequest.nome());
        produto.setPreco(produtoRequest.preco());
        produto = produtoRepository.save(produto);
        
        return new ProdutoResponse(produto.getId(), produto.getNome(), produto.getPreco());
    }

    @Transactional
    public ProdutoResponse atualizarPreco(Long idProduto, BigDecimal preco){
        var optProduto = produtoRepository.findById(idProduto);
        if(optProduto.isPresent()){
            var produto = optProduto.get();
            produto.setPreco(preco);
            return new ProdutoResponse(produto.getId(), produto.getNome(), produto.getPreco());
        }
        return null;
    }

    public List<ProdutoResponse> listar(){
        var produtos = produtoRepository.findAll();
        List<ProdutoResponse> produtosResp = new ArrayList<>();
        produtos.forEach(p -> produtosResp.add(new ProdutoResponse(p.getId(),p.getNome(), p.getPreco())));
        return produtosResp;
    }

    public Optional<ProdutoResponse> obterProduto(Long id){
        var optProduto = produtoRepository.findById(id);
        ProdutoResponse produtoResponse = null;
        if(optProduto.isPresent()) {
            var produto = optProduto.get();
            produtoResponse = new ProdutoResponse(produto.getId(),produto.getNome(), produto.getPreco());
        }
        return Optional.ofNullable(produtoResponse);
    }

    public List<ProdutoResponse> buscarPorNome(String nome){
        return produtoRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(p -> new ProdutoResponse(
                        p.getId(),
                        p.getNome(),
                        p.getPreco()
                ))
                .toList();
    }

    public Page<ProdutoResponse> buscarPorPrecoPaginado(BigDecimal preco, Pageable pageable) {
        return produtoRepository.findByPreco(preco, pageable)
                .map(p -> new ProdutoResponse(
                        p.getId(),
                        p.getNome(),
                        p.getPreco()
                ));

    }
}
