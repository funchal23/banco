package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lucasfunchal.contacorrente.dominio.modelo.ChaveIdempotencia;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ChaveIdempotenciaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IdempotenciaServico {

    private final ChaveIdempotenciaRepositorio repositorio;
    private final ObjectMapper objectMapper;

    @Transactional
    public <T> T executar(String chave, Class<T> tipo, Supplier<T> operacao) {
        Optional<ChaveIdempotencia> existente = repositorio.findByChave(chave);
        if (existente.isPresent()) {
            return deserializar(existente.get().resposta(), tipo);
        }

        T resultado = operacao.get();

        repositorio.save(new ChaveIdempotencia(chave, serializar(resultado), Instant.now()));

        return resultado;
    }

    private String serializar(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao serializar resposta para idempotência", e);
        }
    }

    private <T> T deserializar(String json, Class<T> tipo) {
        try {
            return objectMapper.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao deserializar resposta de idempotência", e);
        }
    }
}
