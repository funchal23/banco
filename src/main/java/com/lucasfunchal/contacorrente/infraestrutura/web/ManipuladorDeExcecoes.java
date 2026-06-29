package com.lucasfunchal.contacorrente.infraestrutura.web;

import com.lucasfunchal.contacorrente.dominio.excecao.ContaEncerradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.ContaNaoEncontradaException;
import com.lucasfunchal.contacorrente.dominio.excecao.DigitoVerificadorInvalidoException;
import com.lucasfunchal.contacorrente.dominio.excecao.DocumentoInvalidoException;
import com.lucasfunchal.contacorrente.dominio.excecao.DominioException;
import com.lucasfunchal.contacorrente.dominio.excecao.SaldoInsuficienteException;
import com.lucasfunchal.contacorrente.dominio.excecao.TransferenciaParaMesmaContaException;
import com.lucasfunchal.contacorrente.dominio.excecao.ValorInvalidoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class ManipuladorDeExcecoes {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrityViolation(DataIntegrityViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Documento já cadastrado");
        problem.setTitle("Conflito de dados");
        return problem;
    }

    @ExceptionHandler(ContaNaoEncontradaException.class)
    public ProblemDetail handleContaNaoEncontrada(ContaNaoEncontradaException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Conta não encontrada");
        return problem;
    }

    @ExceptionHandler(SaldoInsuficienteException.class)
    public ProblemDetail handleSaldoInsuficiente(SaldoInsuficienteException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Saldo insuficiente");
        return problem;
    }

    @ExceptionHandler(ContaEncerradaException.class)
    public ProblemDetail handleContaEncerrada(ContaEncerradaException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conta encerrada");
        return problem;
    }

    @ExceptionHandler({
            DocumentoInvalidoException.class,
            DigitoVerificadorInvalidoException.class,
            ValorInvalidoException.class,
            TransferenciaParaMesmaContaException.class
    })
    public ProblemDetail handleBadRequest(DominioException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Requisição inválida");
        return problem;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Requisição inválida");
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidacao(MethodArgumentNotValidException ex) {
        String detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhes);
        problem.setTitle("Erro de validação");
        return problem;
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ProblemDetail handleHeaderAusente(MissingRequestHeaderException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Header obrigatório ausente: " + ex.getHeaderName());
        problem.setTitle("Header ausente");
        return problem;
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ProblemDetail handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content-Type não suportado. Use: application/json");
        problem.setTitle("Tipo de mídia não suportado");
        return problem;
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ProblemDetail> handleMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_ACCEPTABLE,
                "Formato de resposta não suportado. Use Accept: application/json");
        problem.setTitle("Formato não aceito");
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(problem);
    }
}
