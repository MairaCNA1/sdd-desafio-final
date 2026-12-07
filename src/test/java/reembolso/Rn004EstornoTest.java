package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * RN-004 (estorno) e AMB-011. Os resultados esperados vêm da spec: valor
 * considerado negativo → ignorado, aprovado 0,00, ESTORNO_IGNORADO; não afeta
 * limites, duplicatas nem total. O d-009 do exemplo oficial vale 0,00.
 */
class Rn004EstornoTest {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    @Test
    void rn004_estorno_d009_e_ignorado_com_zero() throws Exception {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        Decisao d009 = EntradaDeTeste.decisaoDe(contexto, "d-009");

        assertNotNull(d009);
        assertEquals(Status.IGNORADO, d009.status());
        assertEquals(ZERO, d009.valorAprovado());
        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, d009.motivo().codigo());
        assertEquals("RN-004", d009.motivo().regra());
        assertNull(d009.detalhes());

        // Na saída, o item mostra o valor original e o aprovado 0,00 (spec, seção 4).
        Item item = contexto.itens().get(EntradaDeTeste.indiceDe(contexto, "d-009"));
        ItemResultado resultado = ItemResultado.de(item, d009);
        assertEquals(new BigDecimal("-45.00"), resultado.valorLancado());
        assertEquals(new BigDecimal("-45.00"), resultado.valorConsiderado());
        assertEquals(ZERO, resultado.valorAprovado());
        assertEquals(Status.IGNORADO, resultado.status());
    }

    @Test
    void rn004_estorno_nao_afeta_total_nem_limite() {
        // O estorno sai da avaliação: aprovado 0,00 (não soma no total) e, por já estar decidido,
        // não é visto pelas etapas seguintes (limites, duplicatas). O item normal segue em avaliação.
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("e-1", "2026-07-03", "alimentacao", "-20.00"),
                EntradaDeTeste.despesa("n-1", "2026-07-03", "alimentacao", "50.00"));

        assertFalse(contexto.emAvaliacao(0), "o estorno é decidido");
        assertEquals(ZERO, contexto.decisao(0).valorAprovado());
        assertTrue(contexto.emAvaliacao(1), "o item normal não é afetado pelo estorno");
    }

    @Test
    void rn004_qualquer_valor_negativo_e_estorno() {
        // Estorno de qualquer valor, inclusive de 1 centavo, e de qualquer categoria da política.
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("e-1", "2026-07-03", "alimentacao", "-0.01"),
                EntradaDeTeste.despesa("e-2", "2026-07-03", "hospedagem", "-480.00"),
                EntradaDeTeste.despesa("e-3", "2026-07-03", "transporte_urbano", "-1000"));

        for (int i = 0; i < 3; i++) {
            assertEquals(Status.IGNORADO, contexto.decisao(i).status(), "item " + (i + 1));
            assertEquals(CodigoMotivo.ESTORNO_IGNORADO, contexto.decisao(i).motivo().codigo());
        }
    }

    @Test
    void rn004_negativo_que_arredonda_para_zero_nao_e_estorno() {
        // RN-002: todas as regras usam o valor considerado. -0,004 vira 0,00, que não é negativo.
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("z-1", "2026-07-03", "alimentacao", "-0.004"));

        assertEquals(new BigDecimal("0.00"), contexto.itens().get(0).valorConsiderado().abs());
        assertTrue(contexto.emAvaliacao(0), "valor considerado 0,00 não é estorno");
    }

    @Test
    void rn004_valor_zero_e_valor_positivo_nao_sao_estorno() {
        // Seção 7: valor zero é despesa comum.
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("z-1", "2026-07-03", "alimentacao", "0"),
                EntradaDeTeste.despesa("p-1", "2026-07-03", "alimentacao", "0.01"));

        assertTrue(contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
    }
}
