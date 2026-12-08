package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Conversão para reais na etapa 1 (T-029, RN-015). Os esperados vêm da spec 2.0: RN-015 (aceites),
 * AMB-024 a AMB-026 e AMB-029, e a seção 9, tabelas 9.3 e 9.4, com o câmbio e a política do envelope.
 */
class Rn015ConversaoTest {

    private static Contexto avaliar(Motor motor, String centroCusto, String... despesas) throws IOException {
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();
        var tabela = politica.escolher(centroCusto == null ? null : TextNode.valueOf(centroCusto));
        return motor.avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(despesas), tabela);
    }

    /** O motor com a política e o câmbio do envelope. */
    private static Motor motorComCambio() throws IOException {
        return new Motor(Rn014TabelaTest.politicaDoEnvelope(), Rn015CambioTest.cambioDoEnvelope());
    }

    /** O motor com as etapas de recusa (2 a 6), o câmbio do envelope e a política do envelope. */
    private static Motor motorDeRecusasComCambio() throws IOException {
        return new Motor(Rn014TabelaTest.politicaDoEnvelope(), Rn015CambioTest.cambioDoEnvelope(), java.util.List.of(
                new EtapaEstorno(), new EtapaCategoria(), new EtapaPeriodo(), new EtapaNotaFiscal(),
                new EtapaDuplicata()));
    }

    /** O motor com a política do envelope e sem arquivo de câmbio. */
    private static Motor motorSemCambio() throws IOException {
        return new Motor(Rn014TabelaTest.politicaDoEnvelope());
    }

    private static String despesa(String id, String data, String categoria, String valor, String moeda,
            String... extras) {
        String[] todos = new String[extras.length + 2];
        todos[0] = "\"moeda\": \"" + moeda + "\"";
        todos[1] = EntradaDeTeste.nota(true);
        System.arraycopy(extras, 0, todos, 2, extras.length);
        return EntradaDeTeste.despesa(id, data, categoria, valor, todos);
    }

    private static Item item(Contexto c, String id) {
        return c.itens().get(EntradaDeTeste.indiceDe(c, id));
    }

    private static Decisao d(Contexto c, String id) {
        return EntradaDeTeste.decisaoDe(c, id);
    }

    @Test
    void rn015_converte_valor_exato_e_arredonda_uma_vez() throws IOException {
        // 22,00 EUR em 14/07 (taxa 5,93) → 130,46.
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL", despesa("e-002", "2026-07-14", "alimentacao", "22.00", "EUR"));

        assertEquals(new BigDecimal("130.46"), item(c, "e-002").valorConsiderado());
        assertEquals(new BigDecimal("22.00"), item(c, "e-002").valorLancado(), "o lançado fica na moeda original");
        assertEquals(new BigDecimal("5.93"), item(c, "e-002").taxaAplicada());
        assertEquals("EUR", item(c, "e-002").moeda());
    }

    @Test
    void rn015_a_conversao_e_feita_antes_do_arredondamento() throws IOException {
        // 0,333 USD × 5,50 = 1,8315 → 1,83. Arredondar antes (0,33 × 5,50 = 1,815) daria 1,82.
        // 10,005 EUR × 5,93 = 59,32965 → 59,33. Arredondar antes (10,01 × 5,93 = 59,3593) daria 59,36.
        Contexto c = avaliar(motorComCambio(), null,
                despesa("a", "2026-07-20", "alimentacao", "0.333", "USD"),
                despesa("b", "2026-07-14", "alimentacao", "10.005", "EUR"));

        assertEquals(new BigDecimal("1.83"), item(c, "a").valorConsiderado());
        assertEquals(new BigDecimal("59.33"), item(c, "b").valorConsiderado());
    }

    @Test
    void rn015_meio_para_cima_na_conversao() throws IOException {
        // 0,5 USD × 5,50 = 2,75 (exato, 2 casas). 1,5 EUR × 5,93 = 8,895 → 8,90 (meio para cima).
        Contexto c = avaliar(motorComCambio(), null,
                despesa("a", "2026-07-20", "alimentacao", "0.5", "USD"),
                despesa("b", "2026-07-14", "alimentacao", "1.5", "EUR"));

        assertEquals(new BigDecimal("2.75"), item(c, "a").valorConsiderado());
        assertEquals(new BigDecimal("8.90"), item(c, "b").valorConsiderado());
    }

    @Test
    void rn015_14_50_eur_vira_85_26() throws IOException {
        // e-003: 14,50 EUR em 15/07 (taxa 5,88) → 85,26, pago por inteiro sob CC-COMERCIAL (limite 90,00).
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL",
                despesa("e-003", "2026-07-15", "alimentacao", "14.50", "EUR", EntradaDeTeste.nota(false)));

        assertEquals(new BigDecimal("85.26"), item(c, "e-003").valorConsiderado());
        assertEquals(Status.APROVADO, d(c, "e-003").status());
        assertEquals(new BigDecimal("85.26"), d(c, "e-003").valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, d(c, "e-003").motivo().codigo());
    }

    @Test
    void rn015_e004_usa_cotacao_de_17_07() throws IOException {
        // e-004: 18/07/2026 é sábado, sem cotação. Vale a de sexta (EUR 5,96): 30,00 → 178,80, cortado a 90,00.
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL", despesa("e-004", "2026-07-18", "alimentacao", "30.00", "EUR"));

        assertEquals(new BigDecimal("178.80"), item(c, "e-004").valorConsiderado());
        assertEquals(new BigDecimal("5.96"), item(c, "e-004").taxaAplicada());
        assertEquals(Status.APROVADO_PARCIAL, d(c, "e-004").status());
        assertEquals(new BigDecimal("90.00"), d(c, "e-004").valorAprovado());
        assertEquals(CodigoMotivo.LIMITE_DIARIO, d(c, "e-004").motivo().codigo());
    }

    @Test
    void rn015_e002_130_46_e_cortado_ao_limite_de_90() throws IOException {
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL", despesa("e-002", "2026-07-14", "alimentacao", "22.00", "EUR"));

        assertEquals(Status.APROVADO_PARCIAL, d(c, "e-002").status());
        assertEquals(new BigDecimal("90.00"), d(c, "e-002").valorAprovado());
    }

    @Test
    void rn015_sem_taxa_e_recusado_com_taxa_de_cambio_ausente() throws IOException {
        // e-006: não há GBP no arquivo de câmbio.
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL", despesa("e-006", "2026-07-21", "representacao", "55.00", "GBP"));

        assertEquals(Status.RECUSADO, d(c, "e-006").status());
        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "e-006").motivo().codigo());
        assertEquals("RN-015", d(c, "e-006").motivo().regra());
        assertEquals(new BigDecimal("0.00"), d(c, "e-006").valorAprovado());
        assertNull(item(c, "e-006").valorConsiderado(), "sem taxa, o valor considerado é nulo");
        assertNull(item(c, "e-006").taxaAplicada());
        assertEquals(new BigDecimal("55.00"), item(c, "e-006").valorLancado());
        assertTrue(d(c, "e-006").motivo().mensagem().contains("GBP"), d(c, "e-006").motivo().mensagem());
        assertNull(d(c, "e-006").detalhes());
    }

    @Test
    void rn015_sem_cotacao_anterior_tambem_e_recusado() throws IOException {
        // O arquivo começa em 13/07: em 10/07 não há EUR anterior, e o sistema não estima.
        Contexto c = avaliar(motorComCambio(), null, despesa("a", "2026-07-10", "alimentacao", "10.00", "EUR"));

        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "a").motivo().codigo());
    }

    @Test
    void rn015_sem_arquivo_de_cambio_so_brl_e_calculada() throws IOException {
        Contexto c = avaliar(motorSemCambio(), null,
                despesa("eur", "2026-07-14", "alimentacao", "10.00", "EUR"),
                despesa("brl", "2026-07-14", "alimentacao", "10.00", "BRL"),
                EntradaDeTeste.despesa("sem", "2026-07-15", "alimentacao", "10.00", EntradaDeTeste.nota(true)));

        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "eur").motivo().codigo());
        assertEquals(Status.APROVADO, d(c, "brl").status());
        assertEquals(Status.APROVADO, d(c, "sem").status());
    }

    @Test
    void rn015_brl_vale_1_sem_consultar_o_arquivo_de_cambio() throws IOException {
        // O câmbio do envelope não tem BRL e não cobre 01/07, mas BRL não consulta a tabela.
        Contexto c = avaliar(motorComCambio(), null,
                EntradaDeTeste.despesa("a", "2026-07-01", "alimentacao", "33.333", EntradaDeTeste.nota(true)),
                despesa("b", "2026-07-02", "alimentacao", "10.00", "brl"));

        assertEquals(new BigDecimal("1.00"), item(c, "a").taxaAplicada());
        assertEquals(new BigDecimal("33.33"), item(c, "a").valorConsiderado());
        assertEquals(new BigDecimal("1.00"), item(c, "b").taxaAplicada());
        assertEquals(Status.APROVADO, d(c, "b").status());
    }

    @Test
    void rn015_item_sem_taxa_nao_e_avaliado_como_estorno_nem_duplicata() throws IOException {
        Contexto c = avaliar(motorComCambio(), null,
                despesa("estorno", "2026-07-21", "alimentacao", "-10.00", "GBP"),
                despesa("g1", "2026-07-21", "alimentacao", "10.00", "GBP", EntradaDeTeste.fornecedor("Padaria")),
                despesa("g2", "2026-07-21", "alimentacao", "10.00", "GBP", EntradaDeTeste.fornecedor("Padaria")));

        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "estorno").motivo().codigo());
        assertEquals(Status.RECUSADO, d(c, "estorno").status());
        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "g1").motivo().codigo());
        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "g2").motivo().codigo(), "não é duplicata");
    }

    @Test
    void rn007_40_usd_vira_220_e_sem_nota_e_recusado() throws IOException {
        // e-005: 40,00 USD em 20/07 (taxa 5,50) = 220,00 em reais, acima de 100,00, sem nota.
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL",
                despesa("e-005", "2026-07-20", "transporte_urbano", "40.00", "USD", EntradaDeTeste.nota(false)));

        assertEquals(new BigDecimal("220.00"), item(c, "e-005").valorConsiderado());
        assertEquals(Status.RECUSADO, d(c, "e-005").status());
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d(c, "e-005").motivo().codigo());
    }

    @Test
    void rn007_a_nota_compara_o_valor_em_reais_e_nao_o_lancado() throws IOException {
        // 19,00 USD (abaixo de 100,00 na moeda original) = 104,50 em reais: exige nota. Com nota, segue.
        Contexto sem = avaliar(motorComCambio(), null,
                despesa("a", "2026-07-20", "alimentacao", "19.00", "USD", EntradaDeTeste.nota(false)));
        Contexto com = avaliar(motorComCambio(), null,
                despesa("a", "2026-07-20", "alimentacao", "19.00", "USD", EntradaDeTeste.nota(true)));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, d(sem, "a").motivo().codigo());
        assertTrue(d(com, "a").status() != Status.RECUSADO);
    }

    @Test
    void rn008_moedas_diferentes_nao_sao_duplicatas() throws IOException {
        // 10,00 EUR em 14/07 = 59,30 em reais, igual a 59,30 BRL: mesma data, categoria, fornecedor e
        // valor considerado, mas moedas diferentes. Não é duplicata.
        Contexto c = avaliar(motorDeRecusasComCambio(), null,
                despesa("brl", "2026-07-14", "transporte_urbano", "59.30", "BRL", EntradaDeTeste.fornecedor("Taxi")),
                despesa("eur", "2026-07-14", "transporte_urbano", "10.00", "EUR", EntradaDeTeste.fornecedor("Taxi")));

        assertEquals(new BigDecimal("59.30"), item(c, "eur").valorConsiderado());
        assertTrue(c.emAvaliacao(EntradaDeTeste.indiceDe(c, "brl")));
        assertTrue(c.emAvaliacao(EntradaDeTeste.indiceDe(c, "eur")), "seguem as duas para os limites");
    }

    @Test
    void rn008_mesma_moeda_mesmo_valor_em_reais_e_duplicata() throws IOException {
        Contexto c = avaliar(motorDeRecusasComCambio(), null,
                despesa("a", "2026-07-14", "transporte_urbano", "10.00", "EUR", EntradaDeTeste.fornecedor("Taxi")),
                despesa("b", "2026-07-14", "transporte_urbano", "10.00", "eur", EntradaDeTeste.fornecedor("Taxi")));

        assertTrue(c.emAvaliacao(EntradaDeTeste.indiceDe(c, "a")));
        assertEquals(CodigoMotivo.DUPLICATA, d(c, "b").motivo().codigo());
    }

    @Test
    void rn004_estorno_em_moeda_estrangeira_e_convertido_e_ignorado() throws IOException {
        Contexto c = avaliar(motorComCambio(), null, despesa("est", "2026-07-14", "alimentacao", "-10.00", "EUR"));

        assertEquals(new BigDecimal("-59.30"), item(c, "est").valorConsiderado());
        assertEquals(Status.IGNORADO, d(c, "est").status());
        assertEquals(CodigoMotivo.ESTORNO_IGNORADO, d(c, "est").motivo().codigo());
    }

    @Test
    void rn004_estorno_em_moeda_estrangeira_nao_consome_o_limite_do_dia() throws IOException {
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL",
                despesa("est", "2026-07-14", "alimentacao", "-10.00", "EUR"),
                despesa("a", "2026-07-14", "alimentacao", "50.00", "BRL"));

        assertEquals(new BigDecimal("50.00"), d(c, "a").valorAprovado());
    }

    @Test
    void rn009_hospedagem_sem_taxa_ainda_cobre_viagem() throws IOException {
        // A hospedagem em GBP é recusada por falta de taxa, mas a estadia ocorreu: 15/07 é dia de viagem.
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL",
                despesa("h", "2026-07-14", "hospedagem", "300.00", "GBP", EntradaDeTeste.descricao("Hotel - 2 diarias")),
                despesa("a", "2026-07-15", "alimentacao", "100.00", "BRL"));

        assertEquals(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, d(c, "h").motivo().codigo());
        Detalhes.LimiteDiario detalhes = (Detalhes.LimiteDiario) d(c, "a").detalhes();
        assertTrue(detalhes.diaDeViagem());
        assertEquals(new BigDecimal("135.00"), detalhes.limiteAplicado());
    }

    @Test
    void rn009_estorno_de_hospedagem_sem_taxa_nao_cobre() throws IOException {
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL",
                despesa("h", "2026-07-14", "hospedagem", "-300.00", "GBP", EntradaDeTeste.descricao("Hotel - 2 diarias")),
                despesa("a", "2026-07-15", "alimentacao", "100.00", "BRL"));

        Detalhes.LimiteDiario detalhes = (Detalhes.LimiteDiario) d(c, "a").detalhes();
        assertFalse(detalhes.diaDeViagem());
        assertEquals(new BigDecimal("90.00"), detalhes.limiteAplicado());
    }

    @Test
    void rn015_hospedagem_em_moeda_estrangeira_tem_o_teto_em_reais() throws IOException {
        // 200,00 EUR em 14/07 = 1.186,00 em reais. "2 diarias" sob CC-COMERCIAL: teto 800,00.
        Contexto c = avaliar(motorComCambio(), "CC-COMERCIAL",
                despesa("h", "2026-07-14", "hospedagem", "200.00", "EUR", EntradaDeTeste.descricao("Hotel - 2 diarias")));

        assertEquals(new BigDecimal("1186.00"), item(c, "h").valorConsiderado());
        assertEquals(Status.APROVADO_PARCIAL, d(c, "h").status());
        assertEquals(new BigDecimal("800.00"), d(c, "h").valorAprovado());
    }

    @Test
    void rn015_item_invalido_nao_e_convertido_e_fica_sem_taxa_e_sem_valor_considerado() throws IOException {
        Contexto c = avaliar(motorComCambio(), null,
                "{\"data\": \"2026-07-14\", \"categoria\": \"alimentacao\", \"valor\": 10.00, \"moeda\": \"EUR\"}");

        assertEquals(CodigoMotivo.DADO_INVALIDO, c.decisao(0).motivo().codigo());
        assertNull(c.itens().get(0).valorConsiderado());
        assertNull(c.itens().get(0).taxaAplicada());
    }

    @Test
    void rn015_brl_com_data_invalida_sai_sem_taxa() throws IOException {
        // AMB-030: a taxa só é registrada quando a data é conhecida, até para BRL.
        Contexto c = avaliar(motorComCambio(), null,
                "{\"id\": \"a\", \"data\": \"2026-02-30\", \"categoria\": \"alimentacao\", \"valor\": 10.00}",
                "{\"id\": \"b\", \"categoria\": \"alimentacao\", \"valor\": 10.00, \"moeda\": \"BRL\"}",
                "{\"id\": \"c\", \"data\": \"2026-07-10\", \"categoria\": \"alimentacao\", \"valor\": 10.00}");

        for (String id : new String[] {"a", "b"}) {
            assertEquals(CodigoMotivo.DADO_INVALIDO, d(c, id).motivo().codigo(), id);
            assertEquals("BRL", item(c, id).moeda(), id);
            assertNull(item(c, id).taxaAplicada(), id);
        }
        assertEquals(new BigDecimal("1.00"), item(c, "c").taxaAplicada(), "data válida: 1,00");
    }

    @Test
    void rn015_moeda_invalida_fica_sem_taxa_e_sem_valor_considerado() throws IOException {
        Contexto c = avaliar(motorComCambio(), null, despesa("a", "2026-07-14", "alimentacao", "10.00", "EURO"));

        assertEquals(CodigoMotivo.DADO_INVALIDO, d(c, "a").motivo().codigo());
        assertNull(item(c, "a").moeda());
        assertNull(item(c, "a").taxaAplicada());
        assertNull(item(c, "a").valorConsiderado());
    }

    // ---- Seção 9, tabelas 9.3 e 9.4 ----

    private static ResultadoCalculo calcular(String arquivo) throws IOException {
        String texto = Files.readString(Path.of("exemplos", "envelope", arquivo), StandardCharsets.UTF_8);
        JsonNode raiz = LeitorJson.ler(texto);
        return new Motor(Rn014TabelaTest.politicaDoEnvelope(), Rn015CambioTest.cambioDoEnvelope()).calcular(raiz);
    }

    @Test
    void rn015_envelope_cc_comercial_bate_com_a_tabela_9_3() throws IOException {
        ResultadoCalculo r = calcular("despesas-envelope.json");

        String[][] tabela = {
                {"e-001", "340.00", "aprovado_parcial", "300.00", "LIMITE_DIARIO"},
                {"e-002", "130.46", "aprovado_parcial", "90.00", "LIMITE_DIARIO"},
                {"e-003", "85.26", "aprovado", "85.26", "DENTRO_DO_LIMITE"},
                {"e-004", "178.80", "aprovado_parcial", "90.00", "LIMITE_DIARIO"},
                {"e-005", "220.00", "recusado", "0.00", "SEM_NOTA_FISCAL"},
                {"e-006", null, "recusado", "0.00", "TAXA_DE_CAMBIO_AUSENTE"},
                {"e-007", "1200.00", "aprovado", "1200.00", "DENTRO_DO_LIMITE"},
                {"e-008", "95.00", "aprovado", "95.00", "DENTRO_DO_LIMITE"},
                {"e-009", "120.00", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
                {"e-010", "88.00", "aprovado", "88.00", "DENTRO_DO_LIMITE"}};
        assertEquals(tabela.length, r.itens().size());
        for (int i = 0; i < tabela.length; i++) {
            ItemResultado item = r.itens().get(i);
            assertEquals(tabela[i][0], item.id());
            assertEquals(tabela[i][1] == null ? null : new BigDecimal(tabela[i][1]), item.valorConsiderado(), tabela[i][0]);
            assertEquals(tabela[i][2], item.status().codigo(), tabela[i][0]);
            assertEquals(new BigDecimal(tabela[i][3]), item.valorAprovado(), tabela[i][0]);
            assertEquals(tabela[i][4], item.motivo().codigo().name(), tabela[i][0]);
        }
        assertEquals(new BigDecimal("1948.26"), r.totalReembolsavel());
    }

    @Test
    void rn015_envelope_cc_desconhecido_bate_com_a_tabela_9_4() throws IOException {
        ResultadoCalculo r = calcular("despesas-envelope-cc-desconhecido.json");

        String[][] tabela = {
                {"f-001", "58.00", "aprovado", "58.00", "DENTRO_DO_LIMITE"},
                {"f-002", "310.00", "aprovado_parcial", "250.00", "LIMITE_HOSPEDAGEM"},
                {"f-003", "190.00", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
                {"f-004", "65.76", "aprovado", "65.76", "DENTRO_DO_LIMITE"}};
        assertEquals(tabela.length, r.itens().size());
        for (int i = 0; i < tabela.length; i++) {
            ItemResultado item = r.itens().get(i);
            assertEquals(tabela[i][0], item.id());
            assertEquals(new BigDecimal(tabela[i][1]), item.valorConsiderado(), tabela[i][0]);
            assertEquals(tabela[i][2], item.status().codigo(), tabela[i][0]);
            assertEquals(new BigDecimal(tabela[i][3]), item.valorAprovado(), tabela[i][0]);
            assertEquals(tabela[i][4], item.motivo().codigo().name(), tabela[i][0]);
        }
        assertEquals(new BigDecimal("373.76"), r.totalReembolsavel());
    }
}
