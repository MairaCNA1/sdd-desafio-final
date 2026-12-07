package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/**
 * RN-006 (período de competência) e AMB-007. Os resultados esperados vêm da
 * spec: a despesa só segue se inicio ≤ data ≤ fim, com extremos inclusivos.
 * d-008 (15/04) é recusado, d-014 (31/07) é aceito, e uma despesa em 01/07 é aceita.
 */
class Rn006PeriodoTest {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private static Contexto avaliarEmData(String data) {
        return EntradaDeTeste.avaliar(EntradaDeTeste.despesa("x-1", data, "alimentacao", "10.00"));
    }

    @Test
    void rn006_d008_de_abril_e_recusado() throws Exception {
        Decisao d008 = EntradaDeTeste.decisaoDe(EntradaDeTeste.avaliarExemploOficial(), "d-008");

        assertNotNull(d008);
        assertEquals(Status.RECUSADO, d008.status());
        assertEquals(ZERO, d008.valorAprovado());
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, d008.motivo().codigo());
        assertEquals("RN-006", d008.motivo().regra());
        // A mensagem diz a data e o período.
        assertTrue(d008.motivo().mensagem().contains("2026-04-15"), d008.motivo().mensagem());
        assertTrue(d008.motivo().mensagem().contains("2026-07-01"), d008.motivo().mensagem());
        assertTrue(d008.motivo().mensagem().contains("2026-07-31"), d008.motivo().mensagem());
    }

    @Test
    void rn006_d014_em_31_07_e_aceito() throws Exception {
        // 31/07 é o último dia do período e é aceito (extremo inclusivo): segue em avaliação.
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        assertTrue(contexto.emAvaliacao(EntradaDeTeste.indiceDe(contexto, "d-014")));
    }

    @Test
    void rn006_data_igual_ao_inicio_e_aceita() {
        // Spec: uma despesa em 01/07 é aceita.
        assertTrue(avaliarEmData("2026-07-01").emAvaliacao(0));
    }

    @Test
    void rn006_data_igual_ao_fim_e_aceita() {
        assertTrue(avaliarEmData("2026-07-31").emAvaliacao(0));
    }

    @Test
    void rn006_um_dia_depois_do_fim_e_recusado() {
        Decisao decisao = avaliarEmData("2026-08-01").decisao(0);

        assertEquals(Status.RECUSADO, decisao.status());
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, decisao.motivo().codigo());
    }

    @Test
    void rn006_um_dia_antes_do_inicio_e_recusado() {
        Decisao decisao = avaliarEmData("2026-06-30").decisao(0);

        assertEquals(Status.RECUSADO, decisao.status());
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, decisao.motivo().codigo());
    }

    @Test
    void rn006_o_periodo_vem_da_entrada_e_nao_de_julho_fixo() {
        // Um período de fevereiro de 2026 (28 dias): 28/02 é o fim e é aceito; 01/03 é recusado.
        Periodo fevereiro = new Periodo(YearMonth.of(2026, 2), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28));
        Contexto contexto = EntradaDeTeste.motorDeRecusas().avaliar(fevereiro, EntradaDeTeste.itens(
                EntradaDeTeste.despesa("a", "2026-02-28", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("b", "2026-03-01", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("c", "2026-07-15", "alimentacao", "10.00")));

        assertTrue(contexto.emAvaliacao(0));
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(1).motivo().codigo());
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(2).motivo().codigo());
    }

    @Test
    void rn006_o_periodo_pode_ser_menor_que_o_mes() {
        // O período é inicio–fim, que pode ser parte do mês (spec, seção 4).
        Periodo meioMes = new Periodo(YearMonth.of(2026, 7), LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 20));
        Contexto contexto = EntradaDeTeste.motorDeRecusas().avaliar(meioMes, EntradaDeTeste.itens(
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("b", "2026-07-10", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("c", "2026-07-20", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("d", "2026-07-21", "alimentacao", "10.00")));

        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(0).motivo().codigo());
        assertTrue(contexto.emAvaliacao(1));
        assertTrue(contexto.emAvaliacao(2));
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(3).motivo().codigo());
    }

    @Test
    void rn006_estorno_fora_do_periodo_recebe_o_motivo_do_estorno() {
        // Seção 8: motivo da regra de menor número. RN-004 vem antes de RN-006.
        Decisao decisao = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("x-1", "2026-04-15", "alimentacao", "-10.00")).decisao(0);

        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, decisao.motivo().codigo());
    }

    @Test
    void rn006_categoria_fora_da_politica_e_fora_do_periodo_recebe_o_motivo_da_categoria() {
        // RN-005 vem antes de RN-006.
        Decisao decisao = EntradaDeTeste.avaliar(
                EntradaDeTeste.despesa("x-1", "2026-04-15", "coworking", "10.00")).decisao(0);

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao.motivo().codigo());
    }

    @Test
    void rn006_item_com_data_invalida_continua_dado_invalido() {
        // RN-001: a data inexistente invalida o item antes de qualquer etapa.
        Contexto contexto = EntradaDeTeste.avaliar(
                "{\"id\": \"x-1\", \"data\": \"2026-02-30\", \"categoria\": \"alimentacao\", \"valor\": 10}");

        assertEquals(CodigoMotivo.DADO_INVALIDO, contexto.decisao(0).motivo().codigo());
    }
}
