package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * RN-008 (duplicatas), AMB-004 e D-002. Os resultados esperados vêm da spec:
 * mesma data, categoria, fornecedor (sem diferenciar maiúsculas) e valor
 * considerado; só entre elegíveis; a primeira é mantida; sem fornecedor nunca é
 * duplicata. d-007 é duplicata de d-006 no exemplo oficial.
 */
class Rn008DuplicataTest {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private static String despesa(String id, String data, String categoria, String valor, String fornecedor,
            String... extras) {
        String[] campos = new String[extras.length + 1];
        campos[0] = fornecedor == null ? "\"descricao\": \"sem fornecedor\"" : EntradaDeTeste.fornecedor(fornecedor);
        System.arraycopy(extras, 0, campos, 1, extras.length);
        return EntradaDeTeste.despesa(id, data, categoria, valor, campos);
    }

    private static void assertDuplicataDe(Decisao decisao, String idMantido) {
        assertNotNull(decisao);
        assertEquals(Status.RECUSADO, decisao.status());
        assertEquals(ZERO, decisao.valorAprovado());
        assertEquals(CodigoMotivo.DUPLICATA, decisao.motivo().codigo());
        assertEquals("RN-008", decisao.motivo().regra());
        assertTrue(decisao.motivo().mensagem().startsWith("Duplicata da despesa " + idMantido + " "),
                decisao.motivo().mensagem());
    }

    @Test
    void rn008_d007_e_duplicata_de_d006() throws Exception {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();

        assertTrue(contexto.emAvaliacao(EntradaDeTeste.indiceDe(contexto, "d-006")), "d-006 é a mantida");
        assertDuplicataDe(EntradaDeTeste.decisaoDe(contexto, "d-007"), "d-006");
    }

    @Test
    void rn008_tres_copias_mantem_so_a_primeira() {
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("b", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("c", "2026-07-09", "alimentacao", "54.90", "Bistro Central"));

        assertTrue(contexto.emAvaliacao(0));
        // As duas últimas são recusadas, e as duas citam a primeira (e não uma à outra).
        assertDuplicataDe(contexto.decisao(1), "a");
        assertDuplicataDe(contexto.decisao(2), "a");
    }

    @Test
    void rn008_primeira_sem_nota_e_segunda_com_nota_paga_a_segunda() {
        // D-002: a comparação é só entre elegíveis. A primeira (acima de 100,00, sem nota) é recusada
        // por falta de nota e fica fora da comparação, então a segunda, com nota, segue (e é paga).
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "150.00", "Bistro Central", EntradaDeTeste.nota(false)),
                despesa("b", "2026-07-09", "alimentacao", "150.00", "Bistro Central", EntradaDeTeste.nota(true)));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, contexto.decisao(0).motivo().codigo());
        assertTrue(contexto.emAvaliacao(1), "a segunda não é duplicata: segue para os limites");
    }

    @Test
    void rn008_fornecedor_ignora_maiusculas() {
        // "Bistro Central" e "bistro central" são o mesmo fornecedor. Espaços nas pontas também não contam.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("b", "2026-07-09", "alimentacao", "54.90", "bistro central"),
                despesa("c", "2026-07-09", "alimentacao", "54.90", "  BISTRO CENTRAL  "));

        assertTrue(contexto.emAvaliacao(0));
        assertDuplicataDe(contexto.decisao(1), "a");
        assertDuplicataDe(contexto.decisao(2), "a");
    }

    @Test
    void rn008_sem_fornecedor_nunca_e_duplicata() {
        // Duas despesas iguais sem fornecedor não são duplicatas.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", null),
                despesa("b", "2026-07-09", "alimentacao", "54.90", null));

        assertTrue(contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
    }

    @Test
    void rn008_fornecedor_vazio_equivale_a_ausente_e_nunca_e_duplicata() {
        // Duas despesas iguais com fornecedor vazio não são duplicatas. Só espaços também é vazio.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", ""),
                despesa("b", "2026-07-09", "alimentacao", "54.90", ""),
                despesa("c", "2026-07-09", "alimentacao", "54.90", "   "));

        for (int i = 0; i < 3; i++) {
            assertTrue(contexto.emAvaliacao(i), "item " + (i + 1));
        }
    }

    @Test
    void rn008_sem_fornecedor_nao_torna_outra_despesa_duplicata() {
        // "Nunca é duplicata nem torna outra duplicata": a com fornecedor e a sem fornecedor seguem as duas.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", null),
                despesa("b", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("c", "2026-07-09", "alimentacao", "54.90", "Bistro Central"));

        assertTrue(contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
        assertDuplicataDe(contexto.decisao(2), "b");
    }

    @Test
    void rn008_descricao_diferente_ainda_e_duplicata() {
        // A descrição e o id não contam.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central", EntradaDeTeste.descricao("Almoco")),
                despesa("b", "2026-07-09", "alimentacao", "54.90", "Bistro Central",
                        EntradaDeTeste.descricao("Almoco com o time")));

        assertTrue(contexto.emAvaliacao(0));
        assertDuplicataDe(contexto.decisao(1), "a");
    }

    @Test
    void rn008_o_que_diferencia_uma_despesa_da_outra() {
        // Data, categoria, fornecedor ou valor diferentes: não são duplicatas.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("base", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("outra-data", "2026-07-10", "alimentacao", "54.90", "Bistro Central"),
                despesa("outra-categoria", "2026-07-09", "transporte_urbano", "54.90", "Bistro Central"),
                despesa("outro-fornecedor", "2026-07-09", "alimentacao", "54.90", "Cantina do Porto"),
                despesa("outro-valor", "2026-07-09", "alimentacao", "54.91", "Bistro Central"));

        for (int i = 0; i < 5; i++) {
            assertTrue(contexto.emAvaliacao(i), "item " + (i + 1));
        }
    }

    @Test
    void rn008_a_comparacao_usa_o_valor_considerado() {
        // RN-002: 54,904 vira 54,90, que é igual ao valor da outra despesa.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("b", "2026-07-09", "alimentacao", "54.904", "Bistro Central"));

        assertDuplicataDe(contexto.decisao(1), "a");
    }

    @Test
    void rn008_a_categoria_e_comparada_normalizada() {
        // RN-003: "ALIMENTACAO" e "alimentacao" são a mesma categoria.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("b", "2026-07-09", "ALIMENTACAO", "54.90", "Bistro Central"));

        assertDuplicataDe(contexto.decisao(1), "a");
    }

    @Test
    void rn008_item_recusado_antes_nao_participa_da_comparacao() {
        // Fora do período (RN-006): a primeira é recusada, e a segunda, igual a ela, é a primeira elegível.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("b", "2026-08-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("c", "2026-08-09", "alimentacao", "54.90", "Bistro Central"));

        assertTrue(contexto.emAvaliacao(0));
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(1).motivo().codigo());
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(2).motivo().codigo());
    }

    @Test
    void rn008_duplicata_sem_nota_acima_do_limite_recebe_o_motivo_da_nota() {
        // Seção 8: motivo da regra de menor número. RN-007 vem antes de RN-008.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "150.00", "Bistro Central", EntradaDeTeste.nota(true)),
                despesa("b", "2026-07-09", "alimentacao", "150.00", "Bistro Central", EntradaDeTeste.nota(false)));

        assertTrue(contexto.emAvaliacao(0));
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, contexto.decisao(1).motivo().codigo());
    }

    @Test
    void rn008_item_invalido_nao_participa_da_comparacao() {
        // RN-001: o item inválido não entra em duplicata. Sem id, ele é DADO_INVALIDO e a outra é a mantida.
        Contexto contexto = EntradaDeTeste.avaliar(
                "{\"data\": \"2026-07-09\", \"categoria\": \"alimentacao\", \"valor\": 54.90,"
                        + " \"fornecedor\": \"Bistro Central\"}",
                despesa("b", "2026-07-09", "alimentacao", "54.90", "Bistro Central"));

        assertEquals(CodigoMotivo.DADO_INVALIDO, contexto.decisao(0).motivo().codigo());
        assertTrue(contexto.emAvaliacao(1));
    }

    @Test
    void rn008_estorno_nao_afeta_duplicatas() {
        // RN-004: o estorno não entra na detecção. Duas despesas iguais com um estorno no meio seguem
        // a regra normal: a segunda é duplicata da primeira.
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a", "2026-07-09", "alimentacao", "54.90", "Bistro Central"),
                despesa("e", "2026-07-09", "alimentacao", "-54.90", "Bistro Central"),
                despesa("b", "2026-07-09", "alimentacao", "54.90", "Bistro Central"));

        assertTrue(contexto.emAvaliacao(0));
        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, contexto.decisao(1).motivo().codigo());
        assertDuplicataDe(contexto.decisao(2), "a");
    }

    @Test
    void rn008_dois_grupos_de_duplicatas_intercalados() {
        Contexto contexto = EntradaDeTeste.avaliar(
                despesa("a1", "2026-07-09", "alimentacao", "10.00", "X"),
                despesa("b1", "2026-07-09", "alimentacao", "20.00", "X"),
                despesa("a2", "2026-07-09", "alimentacao", "10.00", "X"),
                despesa("b2", "2026-07-09", "alimentacao", "20.00", "X"));

        assertTrue(contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
        assertDuplicataDe(contexto.decisao(2), "a1");
        assertDuplicataDe(contexto.decisao(3), "b1");
    }
}
