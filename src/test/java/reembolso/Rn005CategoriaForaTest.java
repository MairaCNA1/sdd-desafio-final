package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * RN-005 (categoria fora da política) e AMB-010. Os resultados esperados vêm da
 * spec: categoria não reconhecida → recusado, CATEGORIA_FORA_DA_POLITICA. O
 * d-005 (coworking, 89,00) do exemplo oficial é recusado.
 */
class Rn005CategoriaForaTest {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private static Decisao decisaoDoUnicoItem(String categoria, String valor) {
        return EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("x-1", "2026-07-03", categoria, valor)).decisao(0);
    }

    @Test
    void rn005_coworking_d005_e_recusado() throws Exception {
        Decisao d005 = EntradaDeTeste.decisaoDe(EntradaDeTeste.avaliarExemploOficial(), "d-005");

        assertNotNull(d005);
        assertEquals(Status.RECUSADO, d005.status());
        assertEquals(ZERO, d005.valorAprovado());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, d005.motivo().codigo());
    }

    @Test
    void rn005_categoria_desconhecida_tem_motivo_e_regra() {
        Decisao decisao = decisaoDoUnicoItem("comida", "30.00");

        assertEquals(Status.RECUSADO, decisao.status());
        assertEquals(ZERO, decisao.valorAprovado());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao.motivo().codigo());
        assertEquals("RN-005", decisao.motivo().regra());
        // A mensagem diz qual categoria não foi reconhecida.
        assertTrue(decisao.motivo().mensagem().contains("comida"), decisao.motivo().mensagem());
        assertNull(decisao.detalhes());
    }

    @Test
    void rn005_categoria_vazia_e_fora_da_politica() {
        // Spec (RN-001, tipos, nulos e vazios): categoria vazia não é reconhecida (RN-005).
        for (String vazia : new String[] {"", "   "}) {
            Decisao decisao = decisaoDoUnicoItem(vazia, "30.00");
            assertEquals(Status.RECUSADO, decisao.status(), "categoria '" + vazia + "'");
            assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao.motivo().codigo());
            assertEquals("RN-005", decisao.motivo().regra());
        }
    }

    @Test
    void rn005_as_tres_categorias_da_politica_seguem() {
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("a", "2026-07-03", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("b", "2026-07-03", "transporte_urbano", "10.00"),
                EntradaDeTeste.despesa("c", "2026-07-03", "hospedagem", "10.00"),
                // RN-003: maiúsculas e espaços nas pontas não importam (d-014 do exemplo oficial).
                EntradaDeTeste.despesa("d", "2026-07-03", "ALIMENTACAO", "10.00"),
                EntradaDeTeste.despesa("e", "2026-07-03", "  Hospedagem  ", "10.00"));

        for (int i = 0; i < 5; i++) {
            assertTrue(contexto.emAvaliacao(i), "item " + (i + 1) + " deveria seguir para as próximas etapas");
        }
    }

    @Test
    void rn005_acento_separador_e_sinonimo_sao_recusados() {
        // RN-003 e AMB-010: sem acentos, sem separadores diferentes e sem sinônimos.
        for (String categoria : new String[] {"alimentação", "transporte-urbano", "transporte urbano",
                "transporte", "hotel", "restaurante"}) {
            Decisao decisao = decisaoDoUnicoItem(categoria, "10.00");
            assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao.motivo().codigo(), categoria);
        }
    }

    @Test
    void rn005_estorno_de_categoria_fora_da_politica_recebe_o_motivo_do_estorno() {
        // Seção 8: o item que falha em mais de uma regra recebe o motivo da de menor número.
        // RN-004 (estorno) vem antes de RN-005.
        Decisao decisao = decisaoDoUnicoItem("coworking", "-10.00");

        assertEquals(Status.IGNORADO, decisao.status());
        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, decisao.motivo().codigo());
    }

    @Test
    void rn005_item_invalido_continua_dado_invalido() {
        // RN-001: o item inválido não entra em nenhuma etapa, nem na da categoria.
        Contexto contexto = EntradaDeTeste.avaliar(
                "{\"id\": \"x-1\", \"data\": \"2026-07-03\", \"categoria\": \"coworking\", \"valor\": \"abc\"}");

        assertEquals(CodigoMotivo.DADO_INVALIDO, contexto.decisao(0).motivo().codigo());
    }

    @Test
    void rn005_item_recusado_pela_categoria_nao_segue_para_as_proximas_etapas() {
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("a", "2026-07-03", "coworking", "89.00"),
                EntradaDeTeste.despesa("b", "2026-07-03", "alimentacao", "10.00"));

        assertEquals(false, contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
    }
}
