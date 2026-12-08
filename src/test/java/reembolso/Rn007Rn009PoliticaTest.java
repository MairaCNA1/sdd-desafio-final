package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.node.TextNode;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * RN-007 (valor da nota fiscal) e RN-009 (cobertura de viagem) com a política lida do arquivo
 * (T-026). Os esperados vêm da spec 2.0 (RN-007, RN-009, AMB-019 e AMB-020) e do arquivo de política.
 */
class Rn007Rn009PoliticaTest {

    private static PoliticaReembolso politicaComNota(String valor) {
        return LeitorPolitica.ler("""
                {"padrao": {"alimentacao": {"limite": 500.00, "periodicidade": "dia"},
                            "hospedagem": {"limite": 250.00, "periodicidade": "diaria"}},
                 "centros_custo": {}, "nota_fiscal_obrigatoria_acima_de": %s,
                 "acrescimo_em_viagem_percentual": 50}""".formatted(valor));
    }

    private static Contexto avaliar(PoliticaReembolso politica, String centroCusto, String... despesas) {
        var tabela = politica.escolher(centroCusto == null ? null : TextNode.valueOf(centroCusto));
        return new Motor(politica).avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(despesas), tabela);
    }

    private static Decisao d(Contexto c, String id) {
        return EntradaDeTeste.decisaoDe(c, id);
    }

    private static String semNota(String id, String data, String categoria, String valor, String... extras) {
        String[] todos = new String[extras.length + 1];
        todos[0] = EntradaDeTeste.nota(false);
        System.arraycopy(extras, 0, todos, 1, extras.length);
        return EntradaDeTeste.despesa(id, data, categoria, valor, todos);
    }

    private static String comNota(String id, String data, String categoria, String valor, String... extras) {
        String[] todos = new String[extras.length + 1];
        todos[0] = EntradaDeTeste.nota(true);
        System.arraycopy(extras, 0, todos, 1, extras.length);
        return EntradaDeTeste.despesa(id, data, categoria, valor, todos);
    }

    // ---- RN-007 ----

    @Test
    void rn007_valor_vem_da_politica() {
        // Com a nota exigida acima de 200,00: 200,00 sem nota segue, 200,01 sem nota é recusado.
        PoliticaReembolso politica = politicaComNota("200.00");

        Contexto c = avaliar(politica, null,
                semNota("a", "2026-07-10", "alimentacao", "200.00"),
                semNota("b", "2026-07-11", "alimentacao", "200.01"));

        assertEquals(Status.APROVADO, d(c, "a").status());
        assertEquals(Status.RECUSADO, d(c, "b").status());
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d(c, "b").motivo().codigo());
        assertTrue(d(c, "b").motivo().mensagem().contains("200,00"), d(c, "b").motivo().mensagem());
    }

    @Test
    void rn007_limite_da_politica_diferente_de_100() {
        // Um item de 150,00 sem nota é recusado quando o limite é 100,00 e passa quando é 150,00.
        Contexto com100 = avaliar(politicaComNota("100.00"), null, semNota("a", "2026-07-10", "alimentacao", "150.00"));
        Contexto com150 = avaliar(politicaComNota("150.00"), null, semNota("a", "2026-07-10", "alimentacao", "150.00"));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d(com100, "a").motivo().codigo());
        assertEquals(Status.APROVADO, d(com150, "a").status());
    }

    @Test
    void rn007_limite_zero_exige_nota_para_qualquer_valor_positivo() {
        Contexto c = avaliar(politicaComNota("0"), null,
                semNota("a", "2026-07-10", "alimentacao", "0.01"),
                semNota("b", "2026-07-11", "alimentacao", "0.00"));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d(c, "a").motivo().codigo());
        assertEquals(Status.APROVADO, d(c, "b").status(), "'acima de' é literal: 0,00 não exige nota");
    }

    @Test
    void rn007_politica_do_envelope_100_00_e_igual_para_todos_os_centros() throws IOException {
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();

        for (String centro : new String[] {"CC-COMERCIAL", "CC-ENG-PLATAFORMA", "CC-ADM", "CC-SUPORTE-N2", null}) {
            Contexto c = avaliar(politica, centro,
                    semNota("a", "2026-07-10", "alimentacao", "100.00"),
                    semNota("b", "2026-07-11", "alimentacao", "100.01"));

            // 100,00 não exige nota (o limite diário do centro pode cortá-lo, mas não é recusa por nota).
            assertTrue(d(c, "a").motivo().codigo() != CodigoMotivo.SEM_NOTA_FISCAL, String.valueOf(centro));
            assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d(c, "b").motivo().codigo(), String.valueOf(centro));
        }
    }

    // ---- RN-009 ----

    @Test
    void rn009_hospedagem_com_limite_zero_ainda_cobre_dias() throws IOException {
        // CC-ENG-PLATAFORMA recusa a hospedagem (limite 0,00), mas a estadia ocorreu: 15/07 é dia de viagem,
        // e a alimentação recebe 75,00 × 1,5 = 112,50.
        Contexto c = avaliar(Rn014TabelaTest.politicaDoEnvelope(), "CC-ENG-PLATAFORMA",
                comNota("h", "2026-07-14", "hospedagem", "480.00", EntradaDeTeste.descricao("Hotel - 2 diarias")),
                comNota("a", "2026-07-15", "alimentacao", "100.00"));

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, d(c, "h").motivo().codigo());
        Detalhes.LimiteDiario detalhes = (Detalhes.LimiteDiario) d(c, "a").detalhes();
        assertTrue(detalhes.diaDeViagem());
        assertEquals(new BigDecimal("112.50"), detalhes.limiteAplicado());
        assertEquals(new BigDecimal("100.00"), d(c, "a").valorAprovado());
    }

    @Test
    void rn009_hospedagem_que_o_cc_nao_lista_nao_cobre() throws IOException {
        // CC-ADM não lista hospedagem: ela é recusada e não cobre o dia 15/07. Vale o limite base de 45,00.
        Contexto c = avaliar(Rn014TabelaTest.politicaDoEnvelope(), "CC-ADM",
                comNota("h", "2026-07-14", "hospedagem", "480.00", EntradaDeTeste.descricao("Hotel - 2 diarias")),
                comNota("a", "2026-07-15", "alimentacao", "100.00"));

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, d(c, "h").motivo().codigo());
        Detalhes.LimiteDiario detalhes = (Detalhes.LimiteDiario) d(c, "a").detalhes();
        assertFalse(detalhes.diaDeViagem());
        assertEquals(new BigDecimal("45.00"), detalhes.limiteAplicado());
        assertEquals(new BigDecimal("45.00"), d(c, "a").valorAprovado());
    }

    @Test
    void rn009_d010_ainda_cobre_14_e_15_sob_cc_eng() throws IOException {
        // O exemplo oficial sob CC-ENG-PLATAFORMA (tabela 9.2): d-010 é recusada, e d-011, em 15/07,
        // é avaliada como dia de viagem com o limite de 112,50.
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();
        var raiz = LeitorJson.ler(Files.readString(Path.of("exemplos", "despesas-exemplo.json"),
                StandardCharsets.UTF_8));
        Periodo periodo = ValidadorEntrada.validarEstrutura(raiz);
        var tabela = politica.escolher(raiz.get("colaborador").get("centro_custo"));
        Contexto c = new Motor(politica).avaliar(periodo, ValidadorEntrada.validarItens(raiz.get("despesas")), tabela);

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, d(c, "d-010").motivo().codigo());
        Detalhes.LimiteDiario d011 = (Detalhes.LimiteDiario) d(c, "d-011").detalhes();
        assertTrue(d011.diaDeViagem());
        assertEquals(new BigDecimal("112.50"), d011.limiteAplicado());
        assertEquals(new BigDecimal("33.33"), d(c, "d-011").valorAprovado());
    }

    @Test
    void rn009_cobertura_so_conta_a_hospedagem_que_a_tabela_lista() throws IOException {
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();
        var itens = EntradaDeTeste.itens(
                comNota("h", "2026-07-14", "hospedagem", "480.00", EntradaDeTeste.descricao("Hotel - 2 diarias")));

        CoberturaViagem comercial = CoberturaViagem.de(itens, politica.escolher(TextNode.valueOf("CC-COMERCIAL")));
        CoberturaViagem eng = CoberturaViagem.de(itens, politica.escolher(TextNode.valueOf("CC-ENG-PLATAFORMA")));
        CoberturaViagem adm = CoberturaViagem.de(itens, politica.escolher(TextNode.valueOf("CC-ADM")));

        assertTrue(comercial.diaDeViagem(LocalDate.of(2026, 7, 15)));
        assertTrue(eng.diaDeViagem(LocalDate.of(2026, 7, 15)), "limite 0,00 ainda cobre");
        assertFalse(adm.diaDeViagem(LocalDate.of(2026, 7, 14)), "a tabela não lista hospedagem");
    }
}
