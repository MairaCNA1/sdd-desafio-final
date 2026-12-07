package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Valores da política v3 conforme a spec: limites diários (RN-010 e seção 4),
 * teto de hospedagem (RN-011) e limite da nota fiscal (RN-007).
 */
class PoliticaTest {

    @Test
    void politica_v3_limites_conforme_a_spec() {
        assertEquals(new BigDecimal("60.00"), Politica.LIMITE_DIARIO_ALIMENTACAO);
        assertEquals(new BigDecimal("80.00"), Politica.LIMITE_DIARIO_TRANSPORTE);
        assertEquals(new BigDecimal("250.00"), Politica.TETO_HOSPEDAGEM_POR_DIARIA);
        assertEquals(new BigDecimal("100.00"), Politica.LIMITE_NOTA_FISCAL);
    }

    @Test
    void politica_v3_limites_em_dia_de_viagem_sao_90_e_120() {
        // RN-010: em dia de viagem os limites são 90,00 e 120,00.
        assertEquals(new BigDecimal("90.000"),
                Politica.LIMITE_DIARIO_ALIMENTACAO.multiply(Politica.FATOR_DIA_DE_VIAGEM));
        assertEquals(new BigDecimal("120.000"),
                Politica.LIMITE_DIARIO_TRANSPORTE.multiply(Politica.FATOR_DIA_DE_VIAGEM));
    }

    @Test
    void politica_v3_categorias_reconhecidas() {
        // RN-003: alimentacao, transporte_urbano e hospedagem.
        assertEquals("alimentacao", Politica.CATEGORIA_ALIMENTACAO);
        assertEquals("transporte_urbano", Politica.CATEGORIA_TRANSPORTE);
        assertEquals("hospedagem", Politica.CATEGORIA_HOSPEDAGEM);
    }
}
