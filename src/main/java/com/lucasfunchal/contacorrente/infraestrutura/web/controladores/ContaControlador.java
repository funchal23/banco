package com.lucasfunchal.contacorrente.infraestrutura.web.controladores;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.Extrato;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.AbrirContaCasoDeUso;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.ConsultarExtratoCasoDeUso;
import com.lucasfunchal.contacorrente.infraestrutura.web.request.AbrirContaRequest;
import com.lucasfunchal.contacorrente.infraestrutura.web.response.ContaResponse;
import com.lucasfunchal.contacorrente.infraestrutura.web.response.ExtratoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/v1/contas", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Contas", description = "Abertura e consulta de contas correntes")
public class ContaControlador {

    private final AbrirContaCasoDeUso abrirContaCasoDeUso;
    private final ConsultarExtratoCasoDeUso consultarExtratoCasoDeUso;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abre uma nova conta corrente")
    public ContaResponse abrir(@Valid @RequestBody AbrirContaRequest request) {
        Documento documento = Documento.parse(request.documento());
        Conta conta = abrirContaCasoDeUso.execute(documento);
        return ContaResponse.from(conta);
    }

    @GetMapping("/{numeroConta}/extrato")
    @Operation(summary = "Consulta extrato paginado de uma conta")
    public ExtratoResponse extrato(
            @PathVariable String numeroConta,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        NumeroConta numero = NumeroConta.parse(numeroConta);
        LocalDate dataInicio = de != null ? de : LocalDate.now();
        LocalDate dataFim = ate != null ? ate : LocalDate.now();
        Extrato extrato = consultarExtratoCasoDeUso.execute(numero, dataInicio, dataFim, pagina, tamanho);
        return ExtratoResponse.from(extrato);
    }
}
