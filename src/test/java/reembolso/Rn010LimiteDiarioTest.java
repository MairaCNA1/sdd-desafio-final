package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * RN-010 (limite diário de alimentação e transporte), AMB-001, AMB-002, AMB-009 e
 * D-008 (detalhes). Os esperados vêm da spec: seção 4 (exemplo), RN-010 e RN-009,
 * seção 7 e a tabela da seção 9. Aqui roda o motor completo, mas só se olha a
 * alimentação e o transporte.
 */
class Rn010LimiteDiarioTest {

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    private static String alimentacao(String id, String data, String valor, String... extras) {
        return EntradaDeTeste.despesa(id, data, "alimentacao", valor, extras);
    }

    private static String transporte(String id, String data, String valor, String... extras) {
        return EntradaDeTeste.despesa(id, data, "transporte_urbano", valor, extras);
    }

    /** Uma hospedagem de 2 diárias que cobre o dia da despesa e o seguinte. */
    private static String hotel(String id, String data) {
        return EntradaDeTeste.despesa(id, data, "hospedagem", "100.00",
                EntradaDeTeste.descricao("Hotel, 2 diarias"), EntradaDeTeste.nota(true));
    }

    private static void assertResultado(Decisao decisao, Status status, String aprovado, CodigoMotivo codigo) {
        assertEquals(status, decisao.status());
        assertEquals(v(aprovado), decisao.valorAprovado());
        assertEquals(codigo, decisao.motivo().codigo());
        assertEquals("RN-010", decisao.motivo().regra());
    }

    private static void assertDetalhes(Decisao decisao, String limite, boolean diaDeViagem) {
        assertEquals(new Detalhes.LimiteDiario(v(limite), diaDeViagem), decisao.detalhes());
    }

    @Test
    void rn010_amb002_d001_60_e_d002_zero() throws IOException {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d001 = EntradaDeTeste.decisaoDe(contexto, "d-001");
        assertResultado(d001, Status.APROVADO_PARCIAL, "60.00", CodigoMotivo.LIMITE_DIARIO);
        assertEquals("Excedente de 12,50 cortado ao limite diário de 60,00", d001.motivo().mensagem());

        Decisao d002 = EntradaDeTeste.decisaoDe(contexto, "d-002");
        assertResultado(d002, Status.RECUSADO, "0.00", CodigoMotivo.LIMITE_DIARIO_ESGOTADO);
        assertEquals("Limite diário de alimentação já consumido", d002.motivo().mensagem());
    }

    @Test
    void rn010_d003_transporte_80() throws IOException {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d003 = EntradaDeTeste.decisaoDe(contexto, "d-003");
        assertResultado(d003, Status.APROVADO_PARCIAL, "80.00", CodigoMotivo.LIMITE_DIARIO);
        assertEquals("Excedente de 20,00 cortado ao limite diário de 80,00", d003.motivo().mensagem());
    }

    @Test
    void rn010_d014_61_corta_para_60() throws IOException {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d014 = EntradaDeTeste.decisaoDe(contexto, "d-014");
        assertResultado(d014, Status.APROVADO_PARCIAL, "60.00", CodigoMotivo.LIMITE_DIARIO);
        assertEquals("Excedente de 1,00 cortado ao limite diário de 60,00", d014.motivo().mensagem());
    }

    @Test
    void rn010_d011_em_dia_de_viagem_limite_90() throws IOException {
        // d-011 (15/07) cai na cobertura da d-010 (14 e 15/07): o limite do dia é 90,00.
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d011 = EntradaDeTeste.decisaoDe(contexto, "d-011");
        assertResultado(d011, Status.APROVADO, "33.33", CodigoMotivo.DENTRO_DO_LIMITE);
        assertDetalhes(d011, "90.00", true);
        assertEquals("Valor dentro do limite diário de 90,00", d011.motivo().mensagem());
    }

    @Test
    void rn010_d011_em_dia_de_viagem_aceita_ate_90_e_corta_o_resto() {
        // O que o limite de 90,00 muda na prática: 95,00 em 15/07 (dia de viagem) paga 90,00.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-14"),
                alimentacao("a", "2026-07-15", "95.00"));

        Decisao a = contexto.decisao(1);
        assertResultado(a, Status.APROVADO_PARCIAL, "90.00", CodigoMotivo.LIMITE_DIARIO);
        assertDetalhes(a, "90.00", true);
    }

    @Test
    void rn010_d006_54_90_integral() throws IOException {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d006 = EntradaDeTeste.decisaoDe(contexto, "d-006");
        assertResultado(d006, Status.APROVADO, "54.90", CodigoMotivo.DENTRO_DO_LIMITE);
        assertEquals("Valor dentro do limite diário de 60,00", d006.motivo().mensagem());
    }

    @Test
    void rn010_d012_47_20_integral() throws IOException {
        // Sábado e "plantao": nada disso muda o cálculo (RN-013).
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d012 = EntradaDeTeste.decisaoDe(contexto, "d-012");
        assertResultado(d012, Status.APROVADO, "47.20", CodigoMotivo.DENTRO_DO_LIMITE);
        assertDetalhes(d012, "60.00", false);
    }

    @Test
    void rn010_valor_igual_ao_saldo_e_pago_inteiro() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "35.00"),
                alimentacao("b", "2026-07-09", "25.00"));

        assertResultado(contexto.decisao(0), Status.APROVADO, "35.00", CodigoMotivo.DENTRO_DO_LIMITE);
        assertResultado(contexto.decisao(1), Status.APROVADO, "25.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_transporte_em_viagem_limite_120() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-14"),
                transporte("t1", "2026-07-14", "100.00"),
                transporte("t2", "2026-07-15", "130.00", EntradaDeTeste.nota(true)));

        Decisao t1 = contexto.decisao(1);
        assertResultado(t1, Status.APROVADO, "100.00", CodigoMotivo.DENTRO_DO_LIMITE);
        assertDetalhes(t1, "120.00", true);

        Decisao t2 = contexto.decisao(2);
        assertResultado(t2, Status.APROVADO_PARCIAL, "120.00", CodigoMotivo.LIMITE_DIARIO);
        assertEquals("Excedente de 10,00 cortado ao limite diário de 120,00", t2.motivo().mensagem());
    }

    @Test
    void rn010_item_recusado_nao_consome_limite_150_sem_nota_e_50() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "150.00", EntradaDeTeste.nota(false)),
                alimentacao("b", "2026-07-09", "50.00"));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, contexto.decisao(0).motivo().codigo());
        assertResultado(contexto.decisao(1), Status.APROVADO, "50.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_valor_zero_com_saldo_esgotado_e_aprovado() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "60.00"),
                alimentacao("b", "2026-07-09", "0.00"));

        assertResultado(contexto.decisao(0), Status.APROVADO, "60.00", CodigoMotivo.DENTRO_DO_LIMITE);
        Decisao zero = contexto.decisao(1);
        assertResultado(zero, Status.APROVADO, "0.00", CodigoMotivo.DENTRO_DO_LIMITE);
        assertDetalhes(zero, "60.00", false);
    }

    @Test
    void rn010_detalhes_em_aprovado_parcial_e_esgotado() {
        // D-008: os três resultados saem com limite_aplicado e dia_de_viagem.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "72.50"),
                alimentacao("b", "2026-07-09", "38.00"),
                alimentacao("c", "2026-07-10", "47.20"));

        assertDetalhes(contexto.decisao(0), "60.00", false);
        assertDetalhes(contexto.decisao(1), "60.00", false);
        assertDetalhes(contexto.decisao(2), "60.00", false);
    }

    @Test
    void rn010_item_recusado_antes_nao_tem_detalhes() throws IOException {
        // Sem nota (d-004), fora da política (d-005), duplicata (d-007), fora do período (d-008) e estorno (d-009).
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        for (String id : new String[] {"d-004", "d-005", "d-007", "d-008", "d-009"}) {
            assertNull(EntradaDeTeste.decisaoDe(contexto, id).detalhes(), id);
        }
    }

    @Test
    void rn010_categorias_tem_saldos_separados_no_mesmo_dia() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "60.00"),
                transporte("t", "2026-07-09", "80.00"));

        assertResultado(contexto.decisao(0), Status.APROVADO, "60.00", CodigoMotivo.DENTRO_DO_LIMITE);
        assertResultado(contexto.decisao(1), Status.APROVADO, "80.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_dias_diferentes_tem_saldos_separados() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "60.00"),
                alimentacao("b", "2026-07-10", "60.00"));

        assertResultado(contexto.decisao(1), Status.APROVADO, "60.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_os_itens_consomem_o_saldo_na_ordem_da_entrada() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "40.00"),
                alimentacao("b", "2026-07-09", "40.00"),
                alimentacao("c", "2026-07-09", "10.00"));

        assertResultado(contexto.decisao(0), Status.APROVADO, "40.00", CodigoMotivo.DENTRO_DO_LIMITE);
        Decisao b = contexto.decisao(1);
        assertResultado(b, Status.APROVADO_PARCIAL, "20.00", CodigoMotivo.LIMITE_DIARIO);
        assertEquals("Excedente de 20,00 cortado ao limite diário de 60,00", b.motivo().mensagem());
        assertResultado(contexto.decisao(2), Status.RECUSADO, "0.00", CodigoMotivo.LIMITE_DIARIO_ESGOTADO);
    }

    @Test
    void rn010_dia_de_saida_do_hotel_volta_ao_limite_base() {
        // Hotel de 2 diárias em 14/07 cobre 14 e 15. Em 16/07 vale o limite base.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-14"),
                alimentacao("a", "2026-07-16", "75.00"));

        Decisao a = contexto.decisao(1);
        assertResultado(a, Status.APROVADO_PARCIAL, "60.00", CodigoMotivo.LIMITE_DIARIO);
        assertDetalhes(a, "60.00", false);
    }

    @Test
    void rn010_o_dia_antes_da_hospedagem_usa_o_limite_base() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-14"),
                alimentacao("a", "2026-07-13", "75.00"));

        assertDetalhes(contexto.decisao(1), "60.00", false);
    }

    @Test
    void rn010_hospedagem_recusada_ainda_amplia_o_limite() {
        // RN-009: hospedagem recusada por falta de nota (acima de 100,00 sem nota) também cobre os dias.
        String hotelSemNota = EntradaDeTeste.despesa("h", "2026-07-14", "hospedagem", "300.00",
                EntradaDeTeste.descricao("Hotel, 2 diarias"), EntradaDeTeste.nota(false));
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotelSemNota, alimentacao("a", "2026-07-15", "85.00"));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, contexto.decisao(0).motivo().codigo());
        assertResultado(contexto.decisao(1), Status.APROVADO, "85.00", CodigoMotivo.DENTRO_DO_LIMITE);
        assertDetalhes(contexto.decisao(1), "90.00", true);
    }

    @Test
    void rn010_estorno_de_hospedagem_nao_amplia_o_limite() {
        String estorno = EntradaDeTeste.despesa("e", "2026-07-14", "hospedagem", "-480.00",
                EntradaDeTeste.descricao("Hotel, 2 diarias"));
        Contexto contexto = EntradaDeTeste.avaliarComLimites(estorno, alimentacao("a", "2026-07-14", "75.00"));

        assertResultado(contexto.decisao(1), Status.APROVADO_PARCIAL, "60.00", CodigoMotivo.LIMITE_DIARIO);
        assertDetalhes(contexto.decisao(1), "60.00", false);
    }

    @Test
    void rn010_o_limite_usa_o_valor_considerado_arredondado() {
        // RN-002: 60,004 vira 60,00 e cabe no limite sem corte.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(alimentacao("a", "2026-07-09", "60.004"));

        assertResultado(contexto.decisao(0), Status.APROVADO, "60.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_duplicata_e_estorno_nao_consomem_limite() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "30.00", EntradaDeTeste.fornecedor("Bistro")),
                alimentacao("b", "2026-07-09", "30.00", EntradaDeTeste.fornecedor("Bistro")),
                alimentacao("e", "2026-07-09", "-30.00"),
                alimentacao("c", "2026-07-09", "30.00", EntradaDeTeste.fornecedor("Padaria")));

        assertResultado(contexto.decisao(0), Status.APROVADO, "30.00", CodigoMotivo.DENTRO_DO_LIMITE);
        assertEquals(CodigoMotivo.DUPLICATA, contexto.decisao(1).motivo().codigo());
        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, contexto.decisao(2).motivo().codigo());
        assertResultado(contexto.decisao(3), Status.APROVADO, "30.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_item_dado_invalido_nao_consome_limite_nem_tem_detalhes() {
        String semId = "{\"data\": \"2026-07-09\", \"categoria\": \"alimentacao\", \"valor\": 60.00}";
        Contexto contexto = EntradaDeTeste.avaliarComLimites(semId, alimentacao("b", "2026-07-09", "60.00"));

        assertEquals(CodigoMotivo.DADO_INVALIDO, contexto.decisao(0).motivo().codigo());
        assertNull(contexto.decisao(0).detalhes());
        assertResultado(contexto.decisao(1), Status.APROVADO, "60.00", CodigoMotivo.DENTRO_DO_LIMITE);
    }

    @Test
    void rn010_categoria_em_maiusculas_usa_o_mesmo_saldo() {
        // RN-003: ALIMENTACAO e alimentacao são a mesma categoria e dividem o saldo do dia.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                alimentacao("a", "2026-07-09", "50.00"),
                EntradaDeTeste.despesa("b", "2026-07-09", "ALIMENTACAO", "50.00"));

        assertResultado(contexto.decisao(1), Status.APROVADO_PARCIAL, "10.00", CodigoMotivo.LIMITE_DIARIO);
    }
}
