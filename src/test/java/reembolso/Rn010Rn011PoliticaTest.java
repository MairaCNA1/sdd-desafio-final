package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.node.TextNode;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * RN-010 e RN-011 com os limites da tabela aplicável (T-025). Os esperados vêm da spec 2.0:
 * RN-010 e RN-011 (aceites e exemplos), seção 9 (tabelas 9.2 a 9.4) e o arquivo de política.
 * As despesas são em reais: a conversão de moeda é a RN-015 (T-029).
 */
class Rn010Rn011PoliticaTest {

    private static Contexto avaliar(PoliticaReembolso politica, String centroCusto, String... despesas) {
        var tabela = politica.escolher(centroCusto == null ? null : TextNode.valueOf(centroCusto));
        return new Motor(politica).avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(despesas), tabela);
    }

    private static Contexto avaliar(String centroCusto, String... despesas) throws IOException {
        return avaliar(Rn014TabelaTest.politicaDoEnvelope(), centroCusto, despesas);
    }

    private static String despesa(String id, String data, String categoria, String valor, String... extras) {
        String[] todos = new String[extras.length + 1];
        todos[0] = EntradaDeTeste.nota(true);
        System.arraycopy(extras, 0, todos, 1, extras.length);
        return EntradaDeTeste.despesa(id, data, categoria, valor, todos);
    }

    private static Decisao d(Contexto c, String id) {
        return EntradaDeTeste.decisaoDe(c, id);
    }

    private static Detalhes.LimiteDiario limiteDiario(Decisao decisao) {
        return (Detalhes.LimiteDiario) decisao.detalhes();
    }

    private static Detalhes.LimiteHospedagem limiteHospedagem(Decisao decisao) {
        return (Detalhes.LimiteHospedagem) decisao.detalhes();
    }

    // ---- RN-010 ----

    @Test
    void rn010_cc_comercial_representacao_300_por_dia() throws IOException {
        // e-001: representação de 340,00 em 13/07 sob CC-COMERCIAL recebe 300,00.
        Contexto c = avaliar("CC-COMERCIAL", despesa("e-001", "2026-07-13", "representacao", "340.00"));

        assertEquals(Status.APROVADO_PARCIAL, d(c, "e-001").status());
        assertEquals(new BigDecimal("300.00"), d(c, "e-001").valorAprovado());
        assertEquals(CodigoMotivo.LIMITE_DIARIO, d(c, "e-001").motivo().codigo());
        assertEquals(new BigDecimal("300.00"), limiteDiario(d(c, "e-001")).limiteAplicado());
    }

    @Test
    void rn010_representacao_soma_por_dia_como_a_alimentacao() throws IOException {
        Contexto c = avaliar("CC-COMERCIAL",
                despesa("r1", "2026-07-13", "representacao", "200.00"),
                despesa("r2", "2026-07-13", "representacao", "200.00"),
                despesa("r3", "2026-07-13", "representacao", "50.00"),
                despesa("r4", "2026-07-14", "representacao", "250.00"));

        assertEquals(new BigDecimal("200.00"), d(c, "r1").valorAprovado());
        assertEquals(new BigDecimal("100.00"), d(c, "r2").valorAprovado());
        assertEquals(Status.RECUSADO, d(c, "r3").status());
        assertEquals(CodigoMotivo.LIMITE_DIARIO_ESGOTADO, d(c, "r3").motivo().codigo());
        assertEquals(new BigDecimal("250.00"), d(c, "r4").valorAprovado(), "outro dia, outro saldo");
    }

    @Test
    void rn010_representacao_nao_recebe_acrescimo_de_viagem() throws IOException {
        // 22/07 é dia de viagem (hospedagem de 3 noites). A representação continua em 300,00, e não 450,00.
        Contexto c = avaliar("CC-COMERCIAL",
                despesa("h", "2026-07-22", "hospedagem", "1200.00", EntradaDeTeste.descricao("Hotel - 3 noites")),
                despesa("r", "2026-07-22", "representacao", "400.00"));

        assertEquals(new BigDecimal("300.00"), d(c, "r").valorAprovado());
        assertEquals(new BigDecimal("300.00"), limiteDiario(d(c, "r")).limiteAplicado());
        assertEquals(true, limiteDiario(d(c, "r")).diaDeViagem(), "o dia é de viagem, mesmo sem acréscimo");
    }

    @Test
    void rn010_e008_95_em_dia_de_viagem_com_limite_135() throws IOException {
        // e-007 (3 noites a partir de 22/07) cobre 23/07. Alimentação 90,00 × 1,5 = 135,00: 95,00 é pago por inteiro.
        Contexto c = avaliar("CC-COMERCIAL",
                despesa("e-007", "2026-07-22", "hospedagem", "1200.00",
                        EntradaDeTeste.descricao("Hotel Londres - 3 noites")),
                despesa("e-008", "2026-07-23", "alimentacao", "95.00"));

        assertEquals(Status.APROVADO, d(c, "e-008").status());
        assertEquals(new BigDecimal("95.00"), d(c, "e-008").valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, d(c, "e-008").motivo().codigo());
        assertEquals(new BigDecimal("135.00"), limiteDiario(d(c, "e-008")).limiteAplicado());
        assertEquals(true, limiteDiario(d(c, "e-008")).diaDeViagem());
    }

    @Test
    void rn010_cc_comercial_transporte_150_e_150_em_viagem_225() throws IOException {
        Contexto c = avaliar("CC-COMERCIAL",
                despesa("t1", "2026-07-10", "transporte_urbano", "200.00"),
                despesa("h", "2026-07-22", "hospedagem", "400.00"),
                despesa("t2", "2026-07-22", "transporte_urbano", "230.00"));

        assertEquals(new BigDecimal("150.00"), d(c, "t1").valorAprovado());
        assertEquals(new BigDecimal("225.00"), d(c, "t2").valorAprovado());
        assertEquals(new BigDecimal("225.00"), limiteDiario(d(c, "t2")).limiteAplicado());
    }

    @Test
    void rn010_acrescimo_percentual_vem_da_politica() {
        // Acréscimo de 20% (e não 50%): 60,00 × 1,2 = 72,00 em dia de viagem.
        PoliticaReembolso politica = LeitorPolitica.ler("""
                {"padrao": {"alimentacao": {"limite": 60.00, "periodicidade": "dia"},
                            "hospedagem": {"limite": 250.00, "periodicidade": "diaria"}},
                 "centros_custo": {}, "nota_fiscal_obrigatoria_acima_de": 100.00,
                 "acrescimo_em_viagem_percentual": 20}""");

        Contexto c = avaliar(politica, null,
                despesa("h", "2026-07-10", "hospedagem", "250.00"),
                despesa("a", "2026-07-10", "alimentacao", "80.00"));

        assertEquals(new BigDecimal("72.00"), d(c, "a").valorAprovado());
        assertEquals(new BigDecimal("72.00"), limiteDiario(d(c, "a")).limiteAplicado());
    }

    @Test
    void rn010_acrescimo_zero_deixa_o_limite_de_viagem_igual_ao_base() {
        PoliticaReembolso politica = LeitorPolitica.ler("""
                {"padrao": {"alimentacao": {"limite": 60, "periodicidade": "dia"},
                            "hospedagem": {"limite": 250, "periodicidade": "diaria"}},
                 "centros_custo": {}, "nota_fiscal_obrigatoria_acima_de": 100,
                 "acrescimo_em_viagem_percentual": 0}""");

        Contexto c = avaliar(politica, null,
                despesa("h", "2026-07-10", "hospedagem", "250.00"),
                despesa("a", "2026-07-10", "alimentacao", "80.00"));

        assertEquals(new BigDecimal("60.00"), d(c, "a").valorAprovado(), "limites inteiros saem com 2 casas");
        assertEquals(new BigDecimal("60.00"), limiteDiario(d(c, "a")).limiteAplicado());
    }

    @Test
    void rn010_cc_eng_alimentacao_75() throws IOException {
        // Tabela 9.2: d-001 (72,50) é pago por inteiro, e d-002 (38,00) recebe os 2,50 que sobram dos 75,00.
        Contexto c = avaliar("CC-ENG-PLATAFORMA",
                despesa("d-001", "2026-07-03", "alimentacao", "72.50"),
                despesa("d-002", "2026-07-03", "alimentacao", "38.00"));

        assertEquals(Status.APROVADO, d(c, "d-001").status());
        assertEquals(new BigDecimal("72.50"), d(c, "d-001").valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, d(c, "d-001").motivo().codigo());
        assertEquals(Status.APROVADO_PARCIAL, d(c, "d-002").status());
        assertEquals(new BigDecimal("2.50"), d(c, "d-002").valorAprovado());
        assertEquals(CodigoMotivo.LIMITE_DIARIO, d(c, "d-002").motivo().codigo());
        assertEquals(new BigDecimal("75.00"), limiteDiario(d(c, "d-002")).limiteAplicado());
    }

    @Test
    void rn010_exemplo_oficial_sob_cc_eng_itens_de_limite_da_tabela_9_2() throws IOException {
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();
        var raiz = LeitorJson.ler(Files.readString(Path.of("exemplos", "despesas-exemplo.json"),
                StandardCharsets.UTF_8));
        Periodo periodo = ValidadorEntrada.validarEstrutura(raiz);
        var tabela = politica.escolher(raiz.get("colaborador").get("centro_custo"));
        Contexto c = new Motor(politica).avaliar(periodo, ValidadorEntrada.validarItens(raiz.get("despesas")), tabela);

        // d-003: transporte 100,00 (limite 80,00). d-006, d-011, d-012 e d-014: alimentação dentro dos 75,00.
        assertEquals(new BigDecimal("80.00"), d(c, "d-003").valorAprovado());
        assertEquals(new BigDecimal("54.90"), d(c, "d-006").valorAprovado());
        assertEquals(new BigDecimal("33.33"), d(c, "d-011").valorAprovado());
        assertEquals(new BigDecimal("47.20"), d(c, "d-012").valorAprovado());
        assertEquals(Status.APROVADO, d(c, "d-014").status(), "61,00 cabe nos 75,00 do CC-ENG-PLATAFORMA");
        assertEquals(new BigDecimal("61.00"), d(c, "d-014").valorAprovado());
    }

    @Test
    void rn010_cc_adm_alimentacao_45_e_transporte_60() throws IOException {
        Contexto c = avaliar("CC-ADM",
                despesa("a", "2026-07-10", "alimentacao", "50.00"),
                despesa("t", "2026-07-10", "transporte_urbano", "70.00"));

        assertEquals(new BigDecimal("45.00"), d(c, "a").valorAprovado());
        assertEquals(new BigDecimal("60.00"), d(c, "t").valorAprovado());
    }

    // ---- RN-011 ----

    @Test
    void rn011_cc_comercial_3_noites_1200() throws IOException {
        // e-007: "3 noites" por 1.200,00 com nota: teto 3 × 400,00 = 1.200,00, pago por inteiro.
        Contexto c = avaliar("CC-COMERCIAL", despesa("e-007", "2026-07-22", "hospedagem", "1200.00",
                EntradaDeTeste.descricao("Hotel Londres - 3 noites")));

        assertEquals(Status.APROVADO, d(c, "e-007").status());
        assertEquals(new BigDecimal("1200.00"), d(c, "e-007").valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, d(c, "e-007").motivo().codigo());
        assertEquals(new BigDecimal("1200.00"), limiteHospedagem(d(c, "e-007")).limiteAplicado());
        assertEquals(BigInteger.valueOf(3), limiteHospedagem(d(c, "e-007")).diariasConsideradas());
    }

    @Test
    void rn011_cc_comercial_acima_do_teto_e_cortado() throws IOException {
        Contexto c = avaliar("CC-COMERCIAL", despesa("h", "2026-07-22", "hospedagem", "1300.00",
                EntradaDeTeste.descricao("Hotel - 3 noites")));

        assertEquals(Status.APROVADO_PARCIAL, d(c, "h").status());
        assertEquals(new BigDecimal("1200.00"), d(c, "h").valorAprovado());
        assertEquals(CodigoMotivo.LIMITE_HOSPEDAGEM, d(c, "h").motivo().codigo());
    }

    @Test
    void rn011_padrao_310_em_1_diaria_paga_250() throws IOException {
        // f-002 do envelope, sob CC-SUPORTE-N2 (vale o padrão): teto 250,00.
        Contexto c = avaliar("CC-SUPORTE-N2", despesa("f-002", "2026-07-10", "hospedagem", "310.00",
                EntradaDeTeste.descricao("Hotel - 1 diaria")));

        assertEquals(Status.APROVADO_PARCIAL, d(c, "f-002").status());
        assertEquals(new BigDecimal("250.00"), d(c, "f-002").valorAprovado());
        assertEquals(CodigoMotivo.LIMITE_HOSPEDAGEM, d(c, "f-002").motivo().codigo());
    }

    @Test
    void rn011_detalhes_com_limite_da_tabela() throws IOException {
        Contexto c = avaliar("CC-COMERCIAL", despesa("h", "2026-07-10", "hospedagem", "900.00",
                EntradaDeTeste.descricao("Hotel - 2 diarias")));

        assertEquals(new BigDecimal("800.00"), limiteHospedagem(d(c, "h")).limiteAplicado());
        assertEquals(BigInteger.valueOf(2), limiteHospedagem(d(c, "h")).diariasConsideradas());
        assertEquals(new BigDecimal("800.00"), d(c, "h").valorAprovado());
    }

    @Test
    void rn011_hospedagem_em_cc_eng_nao_chega_ao_teto_porque_e_recusada_na_categoria() throws IOException {
        Contexto c = avaliar("CC-ENG-PLATAFORMA", despesa("h", "2026-07-10", "hospedagem", "100.00"));

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, d(c, "h").motivo().codigo());
        assertEquals(null, d(c, "h").detalhes(), "recusado antes dos limites não tem detalhes");
    }
}
