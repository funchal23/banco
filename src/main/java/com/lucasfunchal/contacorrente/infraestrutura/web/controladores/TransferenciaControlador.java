package com.lucasfunchal.contacorrente.infraestrutura.web.controladores;

import com.lucasfunchal.contacorrente.aplicacao.servico.IdempotenciaServico;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.porta.entrada.TransferirCasoDeUso;
import com.lucasfunchal.contacorrente.infraestrutura.web.request.TransferirRequest;
import com.lucasfunchal.contacorrente.infraestrutura.web.response.TransferenciaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/transferencias", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Transferências", description = "Transferências entre contas correntes")
public class TransferenciaControlador {

    private final TransferirCasoDeUso transferirCasoDeUso;
    private final IdempotenciaServico idempotenciaServico;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realiza uma transferência entre contas")
    public TransferenciaResponse transferir(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferirRequest request) {
        NumeroConta origem = NumeroConta.parse(request.numeroContaOrigem());
        NumeroConta destino = NumeroConta.parse(request.numeroContaDestino());
        Dinheiro valor = Dinheiro.parse(request.valor());
        return idempotenciaServico.executar(idempotencyKey, TransferenciaResponse.class,
                () -> TransferenciaResponse.from(transferirCasoDeUso.execute(origem, destino, valor), request.numeroContaOrigem()));
    }
}
