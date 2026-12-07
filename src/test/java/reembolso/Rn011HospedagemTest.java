package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;

/**
 * RN-011, AMB-003, D-005 e D-008. Esta classe cobre a leitura de N (T-012) e o teto
 * de hospedagem (T-015). Os esperados vêm da RN-011, da seção 7 e da tabela da seção 9.
 */
class Rn011HospedagemTest {

    private static BigInteger n(String descricao) {
        return LeitorDiarias.ler(descricao);
    }

    private static BigInteger n(long valor) {
        return BigInteger.valueOf(valor);
    }

    // --- T-012: leitura da quantidade de diárias ---

    @Test
    void rn011_d010_2_diarias_le_2() throws Exception {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        String descricao = contexto.itens().get(EntradaDeTeste.indiceDe(contexto, "d-010")).descricao();

        assertEquals(n(2), n(descricao));
    }

    @Test
    void rn011_d013_3_noites_le_3() throws Exception {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        String descricao = contexto.itens().get(EntradaDeTeste.indiceDe(contexto, "d-013")).descricao();

        assertEquals(n(3), n(descricao));
    }

    @Test
    void rn011_duas_diarias_por_extenso_vale_1() {
        assertEquals(n(1), n("Hotel, duas diárias"));
    }

    @Test
    void rn011_0_noites_vale_1() {
        assertEquals(n(1), n("Hotel, 0 noites"));
    }

    @Test
    void rn011_0_noites_e_2_diarias_vale_1() {
        // Só a primeira ocorrência vale, e ela é 0.
        assertEquals(n(1), n("Hotel, 0 noites e 2 diarias"));
    }

    @Test
    void rn011_2_diarias_e_0_noites_vale_2() {
        assertEquals(n(2), n("Hotel, 2 diarias e 0 noites"));
    }

    @Test
    void rn011_sem_numero_vale_1() {
        assertEquals(n(1), n("Hotel Central"));
        assertEquals(n(1), n(""));
    }

    @Test
    void rn011_maiusculas_e_acentos_sao_ignorados() {
        assertEquals(n(4), n("HOTEL, 4 DIÁRIAS"));
        assertEquals(n(5), n("Hotel 5 Noites"));
        assertEquals(n(2), n("Hotel 2 diárias"));
        assertEquals(n(3), n("Hotel 3 diaria"));
        assertEquals(n(1), n("Hotel 1 noite"));
    }

    @Test
    void rn011_1_virgula_5_diarias_vale_1() {
        assertEquals(n(1), n("Hotel, 1,5 diarias"));
        assertEquals(n(1), n("Hotel, 1.5 diarias"));
    }

    @Test
    void rn011_numero_enorme_de_diarias_nao_estoura() {
        String enorme = "9".repeat(40);

        assertEquals(new BigInteger(enorme), n("Hotel, " + enorme + " diarias"));
    }

    @Test
    void rn011_espacos_entre_numero_e_palavra_sao_opcionais() {
        assertEquals(n(2), n("Hotel 2diarias"));
        assertEquals(n(2), n("Hotel 2   diarias"));
    }

    @Test
    void rn011_so_vale_a_primeira_ocorrencia() {
        assertEquals(n(3), n("3 noites e depois 7 diarias"));
    }

    @Test
    void rn011_numero_sem_a_palavra_de_diarias_nao_conta() {
        // O 12 não é seguido de diária nem de noite: só o 2 vale.
        assertEquals(n(2), n("Quarto 12, 2 diarias"));
        assertEquals(n(1), n("Quarto 12, reserva 2026"));
    }

    @Test
    void rn011_palavra_colada_em_outra_nao_conta() {
        assertEquals(n(1), n("2 diariass"));
        assertEquals(n(1), n("2 noitesx"));
    }

    // --- T-015: teto de hospedagem ---

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    /** Hospedagem com nota (acima de 100,00 a nota é obrigatória). */
    private static String hotel(String id, String data, String valor, String descricao, String... extras) {
        String[] campos = new String[extras.length + 2];
        campos[0] = EntradaDeTeste.descricao(descricao);
        campos[1] = EntradaDeTeste.nota(true);
        System.arraycopy(extras, 0, campos, 2, extras.length);
        return EntradaDeTeste.despesa(id, data, "hospedagem", valor, campos);
    }

    private static void assertHospedagem(Decisao decisao, Status status, String aprovado, CodigoMotivo codigo,
            String teto, long diarias) {
        assertEquals(status, decisao.status());
        assertEquals(v(aprovado), decisao.valorAprovado());
        assertEquals(codigo, decisao.motivo().codigo());
        assertEquals("RN-011", decisao.motivo().regra());
        assertEquals(new Detalhes.LimiteHospedagem(v(teto), BigInteger.valueOf(diarias)), decisao.detalhes());
    }

    @Test
    void rn011_d010_480_com_2_diarias_pago_inteiro() throws IOException {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d010 = EntradaDeTeste.decisaoDe(contexto, "d-010");
        assertHospedagem(d010, Status.APROVADO, "480.00", CodigoMotivo.DENTRO_DO_LIMITE, "500.00", 2);
        assertEquals("Valor dentro do teto de hospedagem de 500,00 (2 diárias)", d010.motivo().mensagem());
    }

    @Test
    void rn011_duas_diarias_por_extenso_paga_250() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotel("h", "2026-07-10", "480.00", "Hotel, duas diárias"));

        Decisao h = contexto.decisao(0);
        assertHospedagem(h, Status.APROVADO_PARCIAL, "250.00", CodigoMotivo.LIMITE_HOSPEDAGEM, "250.00", 1);
        assertEquals("Excedente de 230,00 cortado ao teto de hospedagem de 250,00 (1 diária)",
                h.motivo().mensagem());
    }

    @Test
    void rn011_3_diarias_por_800_paga_750() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotel("h", "2026-07-10", "800.00", "Hotel, 3 diarias"));

        Decisao h = contexto.decisao(0);
        assertHospedagem(h, Status.APROVADO_PARCIAL, "750.00", CodigoMotivo.LIMITE_HOSPEDAGEM, "750.00", 3);
        assertEquals("Excedente de 50,00 cortado ao teto de hospedagem de 750,00 (3 diárias)",
                h.motivo().mensagem());
    }

    @Test
    void rn011_duas_hospedagens_no_mesmo_dia_tem_teto_proprio() {
        // Fornecedores diferentes, para não serem duplicatas. Cada uma tem o seu teto de 250,00.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("a", "2026-07-10", "250.00", "Hotel, 1 diaria", EntradaDeTeste.fornecedor("Hotel A")),
                hotel("b", "2026-07-10", "250.00", "Hotel, 1 diaria", EntradaDeTeste.fornecedor("Hotel B")),
                hotel("c", "2026-07-10", "400.00", "Hotel, 1 diaria", EntradaDeTeste.fornecedor("Hotel C")));

        assertHospedagem(contexto.decisao(0), Status.APROVADO, "250.00", CodigoMotivo.DENTRO_DO_LIMITE, "250.00", 1);
        assertHospedagem(contexto.decisao(1), Status.APROVADO, "250.00", CodigoMotivo.DENTRO_DO_LIMITE, "250.00", 1);
        assertHospedagem(contexto.decisao(2), Status.APROVADO_PARCIAL, "250.00", CodigoMotivo.LIMITE_HOSPEDAGEM,
                "250.00", 1);
    }

    @Test
    void rn011_hospedagem_em_viagem_nao_amplia_o_teto() {
        // 15/07 é dia de viagem (coberto pela primeira), e mesmo assim o teto da segunda é 250,00, não 375,00.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("a", "2026-07-14", "480.00", "Hotel, 2 diarias"),
                hotel("b", "2026-07-15", "480.00", "Hotel, 1 diaria", EntradaDeTeste.fornecedor("Outro Hotel")));

        assertHospedagem(contexto.decisao(1), Status.APROVADO_PARCIAL, "250.00", CodigoMotivo.LIMITE_HOSPEDAGEM,
                "250.00", 1);
    }

    @Test
    void rn011_numero_enorme_de_diarias_paga_o_valor_integral() {
        String enorme = "9".repeat(40);
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-10", "480.00", "Hotel, " + enorme + " diarias"));

        Decisao h = contexto.decisao(0);
        assertEquals(Status.APROVADO, h.status());
        assertEquals(v("480.00"), h.valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, h.motivo().codigo());
        assertEquals(new Detalhes.LimiteHospedagem(v("250.00").multiply(new BigDecimal(enorme)),
                new BigInteger(enorme)), h.detalhes());
    }

    @Test
    void rn011_detalhes_trazem_teto_e_diarias_no_pago_inteiro_e_no_parcial() {
        // D-008: os dois resultados da hospedagem saem com limite_aplicado (o teto) e diarias_consideradas (o N).
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("a", "2026-07-10", "480.00", "Hotel, 2 diarias"),
                hotel("b", "2026-07-20", "480.00", "Hotel, 1 diaria", EntradaDeTeste.fornecedor("Outro Hotel")));

        assertEquals(new Detalhes.LimiteHospedagem(v("500.00"), BigInteger.valueOf(2)), contexto.decisao(0).detalhes());
        assertEquals(new Detalhes.LimiteHospedagem(v("250.00"), BigInteger.ONE), contexto.decisao(1).detalhes());
    }

    @Test
    void rn011_0_noites_e_2_diarias_480_com_nota_paga_250() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-10", "480.00", "Hotel, 0 noites e 2 diarias"));

        assertHospedagem(contexto.decisao(0), Status.APROVADO_PARCIAL, "250.00", CodigoMotivo.LIMITE_HOSPEDAGEM,
                "250.00", 1);
    }

    @Test
    void rn011_1_virgula_5_diarias_480_com_nota_paga_250() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-10", "480.00", "Hotel, 1,5 diarias"));

        assertHospedagem(contexto.decisao(0), Status.APROVADO_PARCIAL, "250.00", CodigoMotivo.LIMITE_HOSPEDAGEM,
                "250.00", 1);
    }

    @Test
    void rn011_2_diarias_e_0_noites_480_paga_inteiro() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-10", "480.00", "Hotel, 2 diarias e 0 noites"));

        assertHospedagem(contexto.decisao(0), Status.APROVADO, "480.00", CodigoMotivo.DENTRO_DO_LIMITE, "500.00", 2);
    }

    @Test
    void rn011_valor_igual_ao_teto_e_pago_inteiro() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotel("h", "2026-07-10", "500.00", "Hotel, 2 diarias"));

        assertHospedagem(contexto.decisao(0), Status.APROVADO, "500.00", CodigoMotivo.DENTRO_DO_LIMITE, "500.00", 2);
    }

    @Test
    void rn011_valor_zero_e_aprovado_com_zero() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotel("h", "2026-07-10", "0.00", "Hotel, 2 diarias"));

        assertHospedagem(contexto.decisao(0), Status.APROVADO, "0.00", CodigoMotivo.DENTRO_DO_LIMITE, "500.00", 2);
    }

    @Test
    void rn011_o_teto_usa_o_valor_considerado_arredondado() {
        // RN-002: 250,004 vira 250,00 e cabe no teto de 1 diária.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotel("h", "2026-07-10", "250.004", "Hotel"));

        assertHospedagem(contexto.decisao(0), Status.APROVADO, "250.00", CodigoMotivo.DENTRO_DO_LIMITE, "250.00", 1);
    }

    @Test
    void rn011_hospedagem_recusada_antes_nao_tem_detalhes() throws IOException {
        // d-013 (690,00 sem nota) é recusada por falta de nota antes do teto.
        Contexto contexto = EntradaDeTeste.avaliarExemploOficialComLimites();

        Decisao d013 = EntradaDeTeste.decisaoDe(contexto, "d-013");
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d013.motivo().codigo());
        assertNull(d013.detalhes());
    }

    @Test
    void rn011_a_hospedagem_nao_passa_pelo_limite_diario() {
        // A hospedagem de 480,00 em um dia só não é cortada a 60,00 nem a 90,00.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(hotel("h", "2026-07-10", "480.00", "Hotel, 2 diarias"));

        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, contexto.decisao(0).motivo().codigo());
        assertEquals("RN-011", contexto.decisao(0).motivo().regra());
    }

    @Test
    void rn011_categoria_em_maiusculas_tambem_tem_teto() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(EntradaDeTeste.despesa("h", "2026-07-10", "HOSPEDAGEM",
                "480.00", EntradaDeTeste.descricao("Hotel"), EntradaDeTeste.nota(true)));

        assertHospedagem(contexto.decisao(0), Status.APROVADO_PARCIAL, "250.00", CodigoMotivo.LIMITE_HOSPEDAGEM,
                "250.00", 1);
    }

    @Test
    void rn011_numero_enorme_de_diarias_sai_como_numero_inteiro_na_saida() {
        String enorme = "9".repeat(40);
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                hotel("h", "2026-07-10", "480.00", "Hotel, " + enorme + " diarias"));
        ItemResultado item = ItemResultado.de(contexto.itens().get(0), contexto.decisao(0));

        String texto = SerializadorResultado.serializar(new ResultadoCalculo(
                null, EntradaDeTeste.JULHO.competencia(), v("480.00"), java.util.List.of(item)));

        var diarias = LeitorJson.ler(texto).get("itens").get(0).get("detalhes").get("diarias_consideradas");
        assertEquals(true, diarias.isIntegralNumber());
        assertEquals(new BigInteger(enorme), diarias.bigIntegerValue());
    }

    @Test
    void rn011_a_etapa_de_hospedagem_ignora_as_outras_categorias() {
        // Sozinha, a etapa só decide hospedagem: alimentação e transporte seguem em avaliação.
        Motor so = new Motor(java.util.List.of(new EtapaHospedagem()));
        Contexto contexto = so.avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(
                EntradaDeTeste.despesa("a", "2026-07-10", "alimentacao", "50.00"),
                EntradaDeTeste.despesa("t", "2026-07-10", "transporte_urbano", "50.00"),
                hotel("h", "2026-07-10", "480.00", "Hotel, 2 diarias")));

        assertEquals(true, contexto.emAvaliacao(0));
        assertEquals(true, contexto.emAvaliacao(1));
        assertEquals(false, contexto.emAvaliacao(2));
    }
}
