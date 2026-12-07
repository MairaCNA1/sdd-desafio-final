package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * RN-007 (nota fiscal) e AMB-005, AMB-006, D-004 (P1). Os resultados esperados
 * vêm da spec: valor considerado maior que 100,00 sem nota (ausente = falso) é
 * recusado, SEM_NOTA_FISCAL. d-003 (100,00) segue sem nota. d-004 (100,01) e
 * d-013 (690,00) são recusados. 100,01 com nota segue.
 */
class Rn007NotaFiscalTest {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private static Contexto avaliarUm(String data, String valor, String... extras) {
        return EntradaDeTeste.avaliar(EntradaDeTeste.despesa("x-1", data, "alimentacao", valor, extras));
    }

    private static void assertRecusadoSemNota(Decisao decisao) {
        assertNotNull(decisao);
        assertEquals(Status.RECUSADO, decisao.status());
        assertEquals(ZERO, decisao.valorAprovado());
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, decisao.motivo().codigo());
        assertEquals("RN-007", decisao.motivo().regra());
    }

    @Test
    void rn007_d003_100_00_sem_nota_segue() throws Exception {
        // "Acima de" é literal: exatamente 100,00 não exige nota (AMB-005).
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        assertTrue(contexto.emAvaliacao(EntradaDeTeste.indiceDe(contexto, "d-003")));
    }

    @Test
    void rn007_d004_100_01_sem_nota_e_recusado() throws Exception {
        Decisao d004 = EntradaDeTeste.decisaoDe(EntradaDeTeste.avaliarExemploOficial(), "d-004");

        assertRecusadoSemNota(d004);
        // A mensagem diz o valor e o limite, com vírgula decimal.
        assertTrue(d004.motivo().mensagem().contains("100,01"), d004.motivo().mensagem());
        assertTrue(d004.motivo().mensagem().contains("100,00"), d004.motivo().mensagem());
    }

    @Test
    void rn007_d013_690_sem_nota_e_recusado() throws Exception {
        // A regra vale para qualquer categoria da política, inclusive hospedagem.
        assertRecusadoSemNota(EntradaDeTeste.decisaoDe(EntradaDeTeste.avaliarExemploOficial(), "d-013"));
    }

    @Test
    void rn007_100_004_arredonda_e_dispensa_nota() {
        // RN-002 e seção 7: 100,004 sem nota vira 100,00 e segue. A comparação usa o valor considerado.
        Contexto contexto = avaliarUm("2026-07-03", "100.004");

        assertEquals(new BigDecimal("100.00"), contexto.itens().get(0).valorConsiderado());
        assertTrue(contexto.emAvaliacao(0));
    }

    @Test
    void rn007_100_005_arredonda_para_cima_e_exige_nota() {
        // Meio para cima: 100,005 vira 100,01, que passa de 100,00.
        Contexto contexto = avaliarUm("2026-07-03", "100.005");

        assertEquals(new BigDecimal("100.01"), contexto.itens().get(0).valorConsiderado());
        assertRecusadoSemNota(contexto.decisao(0));
    }

    @Test
    void rn007_nota_ausente_vale_falso() {
        // Sem o campo tem_nota_fiscal, vale falso: 100,01 é recusado.
        assertRecusadoSemNota(avaliarUm("2026-07-03", "100.01").decisao(0));
        // E com o campo explicitamente falso, o resultado é o mesmo.
        assertRecusadoSemNota(avaliarUm("2026-07-03", "100.01", EntradaDeTeste.nota(false)).decisao(0));
    }

    @Test
    void rn007_100_01_com_nota_segue() {
        assertTrue(avaliarUm("2026-07-03", "100.01", EntradaDeTeste.nota(true)).emAvaliacao(0));
        assertTrue(avaliarUm("2026-07-03", "690.00", EntradaDeTeste.nota(true)).emAvaliacao(0));
    }

    @Test
    void rn007_fora_do_periodo_e_sem_nota_recebe_fora_do_periodo() {
        // Seção 7 e AMB-013: acima de 100,00, sem nota e fora do período recebe o motivo da regra
        // de menor número. RN-006 vem antes de RN-007.
        Decisao decisao = avaliarUm("2026-04-15", "150.00").decisao(0);

        assertEquals(Status.RECUSADO, decisao.status());
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, decisao.motivo().codigo());
        assertEquals("RN-006", decisao.motivo().regra());
    }

    @Test
    void rn007_categoria_fora_da_politica_e_sem_nota_recebe_o_motivo_da_categoria() {
        // RN-005 vem antes de RN-007.
        Decisao decisao = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("x-1", "2026-07-03", "coworking", "200.00")).decisao(0);

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao.motivo().codigo());
    }

    @Test
    void rn007_estorno_grande_sem_nota_recebe_o_motivo_do_estorno() {
        // O valor considerado é negativo, então não passa de 100,00, e RN-004 vem antes de qualquer forma.
        Decisao decisao = avaliarUm("2026-07-03", "-500.00").decisao(0);

        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, decisao.motivo().codigo());
    }

    @Test
    void rn007_valor_zero_e_valor_abaixo_do_limite_seguem_sem_nota() {
        assertTrue(avaliarUm("2026-07-03", "0").emAvaliacao(0));
        assertTrue(avaliarUm("2026-07-03", "99.99").emAvaliacao(0));
    }

    @Test
    void rn007_a_nota_e_por_despesa() {
        // AMB-005: a nota é por despesa, comparando o valor individual. Duas despesas de 60,00 no
        // mesmo dia somam 120,00, mas nenhuma passa de 100,00 sozinha, então nenhuma exige nota.
        Contexto contexto = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("a", "2026-07-03", "alimentacao", "60.00"),
                EntradaDeTeste.despesa("b", "2026-07-03", "alimentacao", "60.00"));

        assertTrue(contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
    }
}
