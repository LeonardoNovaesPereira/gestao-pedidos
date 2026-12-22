package br.com.portfolio.gestaopedidos.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(exception = MethodArgumentNotValidException.class)
    private ProblemDetail tratarDTO(MethodArgumentNotValidException ex){
        List<Map<String, String>> saidaErros = new ArrayList<>();
        for (var fe: ex.getBindingResult().getFieldErrors()){
            Map<String, String> errosFormatados = new HashMap<>();
            errosFormatados.put("campo", fe.getField());
            errosFormatados.put("mensagem", fe.getDefaultMessage());
            saidaErros.add(errosFormatados);
        }

        var resp = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        resp.setTitle("Dados inválidos");
        resp.setDetail("Um ou mais campos possuem valores inválidos.");
        resp.setProperty("erros", saidaErros);
        return resp;
    }

    @ExceptionHandler(exception = ProdutoNaoEncontradoException.class)
    private ProblemDetail tratarErro(ProdutoNaoEncontradoException ex){
        var resp = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        resp.setTitle("Produto não encontrado");
        resp.setDetail(ex.getMessage());
        return resp;
    }

    @ExceptionHandler(exception = ProdutoDuplicadoNoPedidoException.class)
    private ProblemDetail tratarErro(ProdutoDuplicadoNoPedidoException ex){
        var resp = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        resp.setTitle("Produto duplicado no pedido");
        resp.setDetail(ex.getMessage());
        return resp;
    }

    @ExceptionHandler(exception = QuantidadeInvalidaProdutosException.class)
    private ProblemDetail tratarErro(QuantidadeInvalidaProdutosException ex) {
        var resp = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        resp.setTitle("Quantidade inválida");
        resp.setDetail(ex.getMessage());
        return resp;
    }
}
