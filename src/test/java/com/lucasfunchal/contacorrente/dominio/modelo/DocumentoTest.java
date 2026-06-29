package com.lucasfunchal.contacorrente.dominio.modelo;

import com.lucasfunchal.contacorrente.dominio.excecao.DocumentoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentoTest {

    @Test
    void deveAceitarCpfValido() {
        Documento doc = Documento.parse("529.982.247-25");

        assertThat(doc.getTipo()).isEqualTo(TipoDocumento.CPF);
        assertThat(doc.getNumero()).isEqualTo("52998224725");
    }

    @Test
    void deveAceitarCpfSemFormatacao() {
        Documento doc = Documento.parse("52998224725");

        assertThat(doc.getTipo()).isEqualTo(TipoDocumento.CPF);
    }

    @Test
    void deveRejeitarCpfInvalido() {
        assertThatThrownBy(() -> Documento.parse("11111111111"))
                .isInstanceOf(DocumentoInvalidoException.class);
    }

    @Test
    void deveAceitarCnpjValido() {
        Documento doc = Documento.parse("11.222.333/0001-81");

        assertThat(doc.getTipo()).isEqualTo(TipoDocumento.CNPJ);
        assertThat(doc.getNumero()).isEqualTo("11222333000181");
    }

    @Test
    void deveRejeitarCnpjInvalido() {
        assertThatThrownBy(() -> Documento.parse("11111111111111"))
                .isInstanceOf(DocumentoInvalidoException.class);
    }

    @Test
    void deveRejeitarComprimentoInvalido() {
        assertThatThrownBy(() -> Documento.parse("12345"))
                .isInstanceOf(DocumentoInvalidoException.class);
    }

    @Test
    void deveRejeitarNulo() {
        assertThatThrownBy(() -> Documento.parse(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void restoreNaoValidaDocumento() {
        Documento doc = Documento.restore(TipoDocumento.CPF, "00000000000");

        assertThat(doc.getNumero()).isEqualTo("00000000000");
    }
}
