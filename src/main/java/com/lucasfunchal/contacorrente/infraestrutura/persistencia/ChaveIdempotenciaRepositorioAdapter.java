package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import com.lucasfunchal.contacorrente.dominio.modelo.ChaveIdempotencia;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ChaveIdempotenciaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChaveIdempotenciaRepositorioAdapter implements ChaveIdempotenciaRepositorio {

    private final ChaveIdempotenciaJpaRepositorio repositorio;

    @Override
    public Optional<ChaveIdempotencia> findByChave(String chave) {
        return repositorio.findById(chave)
                .map(e -> new ChaveIdempotencia(e.getChave(), e.getResposta(), e.getCriadoEm()));
    }

    @Override
    public void save(ChaveIdempotencia chaveIdempotencia) {
        ChaveIdempotenciaEntidadeJpa entidade = new ChaveIdempotenciaEntidadeJpa();
        entidade.setChave(chaveIdempotencia.chave());
        entidade.setResposta(chaveIdempotencia.resposta());
        entidade.setCriadoEm(chaveIdempotencia.criadoEm());
        repositorio.save(entidade);
    }
}