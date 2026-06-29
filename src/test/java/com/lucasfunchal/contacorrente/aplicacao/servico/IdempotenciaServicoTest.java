package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lucasfunchal.contacorrente.dominio.modelo.ChaveIdempotencia;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ChaveIdempotenciaRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdempotenciaServicoTest {

    @Mock
    private ChaveIdempotenciaRepositorio repositorio;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private IdempotenciaServico servico;

    @Test
    void deveExecutarOperacaoEPersistirRespostaParaChaveNova() {
        String chave = "chave-nova";
        String resultado = "operacao executada";
        when(repositorio.findByChave(chave)).thenReturn(Optional.empty());

        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(resultado);

        String retorno = servico.executar(chave, String.class, supplier);

        assertThat(retorno).isEqualTo(resultado);
        verify(supplier, times(1)).get();
        verify(repositorio, times(1)).save(any(ChaveIdempotencia.class));
    }

    @Test
    void deveRetornarRespostaCacheadaSemExecutarOperacaoParaChaveDuplicada() throws Exception {
        String chave = "chave-existente";
        String resultado = "resultado cacheado";
        String respostaJson = objectMapper.writeValueAsString(resultado);
        ChaveIdempotencia cached = new ChaveIdempotencia(chave, respostaJson, Instant.now());

        when(repositorio.findByChave(chave)).thenReturn(Optional.of(cached));

        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);

        String retorno = servico.executar(chave, String.class, supplier);

        assertThat(retorno).isEqualTo(resultado);
        verify(supplier, never()).get();
        verify(repositorio, never()).save(any());
    }

    @Test
    void deveSalvarChaveComRespostaSerializada() throws Exception {
        String chave = "chave-serializacao";
        String resultado = "resposta serializada";
        when(repositorio.findByChave(chave)).thenReturn(Optional.empty());

        @SuppressWarnings("unchecked")
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(resultado);

        servico.executar(chave, String.class, supplier);

        ArgumentCaptor<ChaveIdempotencia> captor = ArgumentCaptor.forClass(ChaveIdempotencia.class);
        verify(repositorio).save(captor.capture());

        ChaveIdempotencia salva = captor.getValue();
        assertThat(salva.chave()).isEqualTo(chave);
        assertThat(salva.resposta()).isEqualTo(objectMapper.writeValueAsString(resultado));
        assertThat(salva.criadoEm()).isNotNull();
    }
}
