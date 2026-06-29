package com.lucasfunchal.contacorrente.infraestrutura.web.controladores;

import com.lucasfunchal.contacorrente.aplicacao.servico.IdempotenciaServico;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.DepositarCasoDeUso;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.SacarCasoDeUso;
import com.lucasfunchal.contacorrente.infraestrutura.web.request.MovimentacaoRequest;
import com.lucasfunchal.contacorrente.infraestrutura.web.response.MovimentacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/contas", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Movimentações", description = "Depósitos e saques em conta corrente")
public class MovimentacaoControlador {

    private final DepositarCasoDeUso depositarCasoDeUso;
    private final SacarCasoDeUso sacarCasoDeUso;
    private final IdempotenciaServico idempotenciaServico;

    @PostMapping(value = "/{numeroConta}/depositos", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realiza um depósito na conta")
    public MovimentacaoResponse depositar(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @PathVariable String numeroConta,
            @Valid @RequestBody MovimentacaoRequest request) {
        NumeroConta numero = NumeroConta.parse(numeroConta);
        Dinheiro valor = Dinheiro.parse(request.valor());
        return idempotenciaServico.executar(idempotencyKey, MovimentacaoResponse.class,
                () -> MovimentacaoResponse.from(depositarCasoDeUso.execute(numero, valor), numeroConta));
    }

    @PostMapping(value = "/{numeroConta}/saques", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realiza um saque na conta")
    public MovimentacaoResponse sacar(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @PathVariable String numeroConta,
            @Valid @RequestBody MovimentacaoRequest request) {
        NumeroConta numero = NumeroConta.parse(numeroConta);
        Dinheiro valor = Dinheiro.parse(request.valor());
        return idempotenciaServico.executar(idempotencyKey, MovimentacaoResponse.class,
                () -> MovimentacaoResponse.from(sacarCasoDeUso.execute(numero, valor), numeroConta));
    }
}
