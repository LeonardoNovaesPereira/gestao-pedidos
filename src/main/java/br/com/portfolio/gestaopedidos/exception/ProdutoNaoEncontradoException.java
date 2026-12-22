package br.com.portfolio.gestaopedidos.exception;

public class ProdutoNaoEncontradoException extends RuntimeException{


    public ProdutoNaoEncontradoException(String message) {
        super(message);
    }
}
