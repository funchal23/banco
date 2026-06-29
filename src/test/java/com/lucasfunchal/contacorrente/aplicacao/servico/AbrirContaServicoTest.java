package com.lucasfunchal.contacorrente.aplicacao.servico;

import com.lucasfunchal.contacorrente.dominio.modelo.Conta;
import com.lucasfunchal.contacorrente.dominio.modelo.Documento;
import com.lucasfunchal.contacorrente.dominio.modelo.NumeroConta;
import com.lucasfunchal.contacorrente.dominio.modelo.TipoDocumento;
import com.lucasfunchal.contacorrente.dominio.porta.saida.ContaRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbrirContaServicoTest {

    @Mock
    private ContaRepositorio contaRepositorio;

    @InjectMocks
    private AbrirContaServico servico;

    @Test
    void deveAbrirContaComNumeroDaSequencia() {
        Documento documento = Documento.restore(TipoDocumento.CPF, "52998224725");
        when(contaRepositorio.nextAccountNumber()).thenReturn(5L);
        when(contaRepositorio.save(any(Conta.class))).thenAnswer(i -> i.getArgument(0));

        Conta conta = servico.execute(documento);

        assertThat(conta.getNumeroConta().getNumero()).isEqualTo(5L);
        assertThat(conta.getNumeroConta().getDigitoVerificador()).isEqualTo(5);
        assertThat(conta.getDocumento()).isEqualTo(documento);
    }

    @Test
    void devePersistirContaAposAbrir() {
        Documento documento = Documento.restore(TipoDocumento.CPF, "52998224725");
        when(contaRepositorio.nextAccountNumber()).thenReturn(1L);
        ArgumentCaptor<Conta> captor = ArgumentCaptor.forClass(Conta.class);
        when(contaRepositorio.save(captor.capture())).thenAnswer(i -> i.getArgument(0));

        servico.execute(documento);

        Conta contaSalva = captor.getValue();
        assertThat(contaSalva.getNumeroConta()).isEqualTo(NumeroConta.fromSequence(1L));
    }
}
