package br.com.conuv.foodtruck.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<RespostaErro> tratarNaoEncontrado(
            RecursoNaoEncontradoException ex) {

        RespostaErro erro = new RespostaErro(
                404,
                "Recurso não encontrado",
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<RespostaErro> tratarDadosInvalidos(
            DadosInvalidosException ex) {

        RespostaErro erro = new RespostaErro(
                400,
                "Dados inválidos",
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    public record RespostaErro(
            int status,
            String erro,
            String mensagem,
            LocalDateTime dataHora
    ) {
    }
}