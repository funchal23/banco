package com.lucasfunchal.contacorrente.infraestrutura.persistencia;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Dinheiro;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.StatusConta;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoDocumento;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContaRepositorioAdapter implements ContaRepositorio {

    private final ContaJpaRepositorio repositorio;

    @Override
    public Conta save(Conta conta) {
        repositorio.save(toEntity(conta));
        return conta;
    }

    @Override
    public Optional<Conta> findByNumber(NumeroConta numeroConta) {
        return repositorio.findByNumeroConta(numeroConta.getNumero()).map(this::toDomain);
    }

    @Override
    public Optional<Conta> findByNumberWithLock(NumeroConta numeroConta) {
        return repositorio.findByNumeroContaWithLock(numeroConta.getNumero()).map(this::toDomain);
    }

    @Override
    public long nextAccountNumber() {
        return repositorio.nextAccountNumber();
    }

    private ContaEntidadeJpa toEntity(Conta conta) {
        ContaEntidadeJpa e = new ContaEntidadeJpa();
        e.setId(conta.getId());
        e.setNumeroConta(conta.getNumeroConta().getNumero());
        e.setDigitoVerificador(conta.getNumeroConta().getDigitoVerificador());
        e.setTipoDocumento(conta.getDocumento().getTipo().name());
        e.setNumeroDocumento(conta.getDocumento().getNumero());
        e.setSaldo(conta.getSaldo().getValor());
        e.setStatus(conta.getStatus().name());
        e.setCriadoEm(conta.getCriadoEm());
        return e;
    }

    private Conta toDomain(ContaEntidadeJpa e) {
        return Conta.restore(
                e.getId(),
                NumeroConta.from(e.getNumeroConta(), e.getDigitoVerificador()),
                Documento.restore(TipoDocumento.valueOf(e.getTipoDocumento()), e.getNumeroDocumento()),
                Dinheiro.parse(e.getSaldo()),
                StatusConta.valueOf(e.getStatus()),
                e.getCriadoEm()
        );
    }
}
