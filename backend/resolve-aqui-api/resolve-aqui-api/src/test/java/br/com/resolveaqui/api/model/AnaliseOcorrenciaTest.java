
package br.com.resolveaqui.api.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AnaliseOcorrenciaTest {

    @Test
    void deveCriarAnaliseOcorrenciaComConstrutorPadrao() {
        AnaliseOcorrencia analise = new AnaliseOcorrencia();

        assertNotNull(analise);
    }
}
