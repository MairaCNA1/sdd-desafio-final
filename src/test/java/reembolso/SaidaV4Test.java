package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * A saída da spec 2.0 (T-030): {@code politica_aplicada} na raiz e {@code moeda} e
 * {@code taxa_aplicada} em cada item (seção 4, AMB-027). O esperado vem da seção 4 da spec e dos
 * arquivos do envelope. Os testes passam pelo motor e pelo serializador, de ponta a ponta.
 */
class SaidaV4Test {

    private static String saida(String arquivo, Motor motor) throws IOException {
        String texto = Files.readString(Path.of("exemplos", "envelope", arquivo), StandardCharsets.UTF_8);
        return SerializadorResultado.serializar(motor.calcular(LeitorJson.ler(texto)));
    }

    private static Motor motorDoEnvelope() throws IOException {
        return new Motor(Rn014TabelaTest.politicaDoEnvelope(), Rn015CambioTest.cambioDoEnvelope());
    }

    private static JsonNode item(JsonNode saida, String id) {
        for (JsonNode item : saida.get("itens")) {
            if (id.equals(item.get("id").textValue())) {
                return item;
            }
        }
        throw new IllegalArgumentException(id);
    }

    private static String num(JsonNode no) {
        return no.decimalValue().toPlainString();
    }

    private static JsonNode saidaDe(String entrada, Motor motor) {
        return LeitorJson.ler(SerializadorResultado.serializar(motor.calcular(LeitorJson.ler(entrada))));
    }

    private static String entrada(String colaborador, String... despesas) {
        return "{" + colaborador + "\"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, \"despesas\": [" + String.join(", ", despesas) + "]}";
    }

    @Test
    void saida_traz_politica_aplicada_na_raiz() throws IOException {
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope.json", motorDoEnvelope()));

        JsonNode politica = saida.get("politica_aplicada");
        assertEquals("v4", politica.get("versao").textValue());
        assertEquals("2026-07-01", politica.get("vigencia").textValue());
        assertEquals("CC-COMERCIAL", politica.get("centro_custo").textValue());
        assertEquals("centro_custo", politica.get("origem").textValue());
        assertEquals(4, politica.size());
    }

    @Test
    void saida_politica_aplicada_origem_padrao_e_centro_custo_nulo() throws IOException {
        // Sem centro de custo na entrada: vale o padrão e o centro sai nulo.
        JsonNode saida = saidaDe(entrada("", EntradaDeTeste.despesa("a", "2026-07-10", "alimentacao", "10.00")),
                new Motor(Rn014TabelaTest.politicaDoEnvelope()));

        JsonNode politica = saida.get("politica_aplicada");
        assertEquals("padrao", politica.get("origem").textValue());
        assertTrue(politica.get("centro_custo").isNull());
        assertEquals("v4", politica.get("versao").textValue());
    }

    @Test
    void saida_politica_aplicada_de_centro_desconhecido_traz_o_centro_e_origem_padrao() throws IOException {
        // CC-SUPORTE-N2 não consta na política: vale o padrão, e a saída diz qual centro veio na entrada.
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope-cc-desconhecido.json", motorDoEnvelope()));

        assertEquals("CC-SUPORTE-N2", saida.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals("padrao", saida.get("politica_aplicada").get("origem").textValue());
    }

    @Test
    void saida_politica_aplicada_centro_vazio_ou_numero_sai_nulo_e_padrao() throws IOException {
        for (String centro : new String[] {"\"\"", "\"   \"", "7", "null"}) {
            JsonNode saida = saidaDe(entrada("\"colaborador\": {\"id\": \"c\", \"centro_custo\": " + centro + "}, ",
                    EntradaDeTeste.despesa("a", "2026-07-10", "alimentacao", "10.00")),
                    new Motor(Rn014TabelaTest.politicaDoEnvelope()));

            assertTrue(saida.get("politica_aplicada").get("centro_custo").isNull(), centro);
            assertEquals("padrao", saida.get("politica_aplicada").get("origem").textValue(), centro);
        }
    }

    @Test
    void saida_politica_aplicada_centro_com_outras_maiusculas_e_espacos_sai_sem_espacos() throws IOException {
        JsonNode saida = saidaDe(entrada("\"colaborador\": {\"id\": \"c\", \"centro_custo\": \"  cc-adm \"}, ",
                EntradaDeTeste.despesa("a", "2026-07-10", "alimentacao", "10.00")),
                new Motor(Rn014TabelaTest.politicaDoEnvelope()));

        assertEquals("cc-adm", saida.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals("centro_custo", saida.get("politica_aplicada").get("origem").textValue());
    }

    @Test
    void saida_politica_aplicada_sem_versao_e_vigencia_sai_nula() {
        PoliticaReembolso politica = LeitorPolitica.ler("""
                {"padrao": {"alimentacao": {"limite": 60, "periodicidade": "dia"}}, "centros_custo": {},
                 "nota_fiscal_obrigatoria_acima_de": 100, "acrescimo_em_viagem_percentual": 50}""");

        JsonNode saida = saidaDe(entrada("", EntradaDeTeste.despesa("a", "2026-07-10", "alimentacao", "10.00")),
                new Motor(politica));

        assertTrue(saida.get("politica_aplicada").get("versao").isNull());
        assertTrue(saida.get("politica_aplicada").get("vigencia").isNull());
    }

    @Test
    void saida_item_traz_moeda_e_taxa_aplicada() throws IOException {
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope.json", motorDoEnvelope()));

        JsonNode e002 = item(saida, "e-002");
        assertEquals("EUR", e002.get("moeda").textValue());
        assertEquals("5.93", num(e002.get("taxa_aplicada")));
        assertEquals("130.46", num(e002.get("valor_considerado")));
        // e-004 é sábado: usa a cotação de sexta, e a saída mostra a taxa que foi usada.
        assertEquals("5.96", num(item(saida, "e-004").get("taxa_aplicada")));
        assertEquals("USD", item(saida, "e-005").get("moeda").textValue());
        assertEquals("5.50", num(item(saida, "e-005").get("taxa_aplicada")));
    }

    @Test
    void saida_taxa_brl_e_1_00() throws IOException {
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope.json", motorDoEnvelope()));

        // e-001 tem moeda BRL explícita, e e-010 não tem moeda: ambos saem BRL com taxa 1.00.
        for (String id : new String[] {"e-001", "e-010"}) {
            assertEquals("BRL", item(saida, id).get("moeda").textValue(), id);
            assertEquals("1.00", num(item(saida, id).get("taxa_aplicada")), id);
        }
        String texto = saida("despesas-envelope.json", motorDoEnvelope());
        assertTrue(texto.contains("\"taxa_aplicada\": 1.00"), "o número sai com 2 casas, sem aspas");
    }

    @Test
    void saida_taxa_sai_como_lida_com_no_minimo_duas_casas() {
        Cambio cambio = LeitorCambio.ler("{\"taxas\": {\"2026-07-10\": {\"EUR\": 5.9, \"USD\": 5.1234, \"GBP\": 7}}}");
        Motor motor = new Motor(Politica.v3(), cambio);

        String texto = SerializadorResultado.serializar(motor.calcular(LeitorJson.ler(entrada("",
                EntradaDeTeste.despesa("e", "2026-07-10", "alimentacao", "1", "\"moeda\": \"EUR\""),
                EntradaDeTeste.despesa("u", "2026-07-10", "alimentacao", "1", "\"moeda\": \"USD\""),
                EntradaDeTeste.despesa("g", "2026-07-10", "alimentacao", "1", "\"moeda\": \"GBP\"")))));
        JsonNode saida = LeitorJson.ler(texto);

        assertEquals("5.90", num(item(saida, "e").get("taxa_aplicada")), "completada até 2 casas");
        assertEquals("5.1234", num(item(saida, "u").get("taxa_aplicada")), "casas a mais ficam como estão");
        assertEquals("7.00", num(item(saida, "g").get("taxa_aplicada")));
        assertFalse(NOTACAO.matcher(texto).find(), texto);
    }

    private static final java.util.regex.Pattern NOTACAO = java.util.regex.Pattern.compile("[0-9][eE][+-]?[0-9]");

    @Test
    void saida_item_sem_taxa_tem_valor_considerado_nulo() throws IOException {
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope.json", motorDoEnvelope()));

        JsonNode e006 = item(saida, "e-006");
        assertEquals("GBP", e006.get("moeda").textValue());
        assertTrue(e006.get("taxa_aplicada").isNull());
        assertTrue(e006.get("valor_considerado").isNull());
        assertEquals("55.00", num(e006.get("valor_lancado")));
        assertEquals("0.00", num(e006.get("valor_aprovado")));
        assertEquals("recusado", e006.get("status").textValue());
        assertEquals("TAXA_DE_CAMBIO_AUSENTE", e006.get("motivo").get("codigo").textValue());
        assertEquals("RN-015", e006.get("motivo").get("regra").textValue());
        assertFalse(e006.has("detalhes"));
    }

    @Test
    void saida_valor_lancado_fica_na_moeda_original() throws IOException {
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope.json", motorDoEnvelope()));

        // e-005: 40,00 USD lançados, 220,00 em reais considerados. O lançado não é convertido (D-007, AMB-027).
        assertEquals("40.00", num(item(saida, "e-005").get("valor_lancado")));
        assertEquals("220.00", num(item(saida, "e-005").get("valor_considerado")));
        assertEquals("22.00", num(item(saida, "e-002").get("valor_lancado")));
    }

    @Test
    void saida_total_e_valores_aprovados_estao_em_reais() throws IOException {
        JsonNode saida = LeitorJson.ler(saida("despesas-envelope.json", motorDoEnvelope()));

        assertEquals("1948.26", num(saida.get("total_reembolsavel")));
        assertEquals("90.00", num(item(saida, "e-002").get("valor_aprovado")));
    }

    @Test
    void saida_moeda_invalida_sai_com_moeda_e_taxa_nulas() throws IOException {
        JsonNode saida = saidaDe(entrada("", EntradaDeTeste.despesa("a", "2026-07-10", "alimentacao", "10.00",
                "\"moeda\": \"EURO\"")), motorDoEnvelope());

        JsonNode a = item(saida, "a");
        assertTrue(a.get("moeda").isNull());
        assertTrue(a.get("taxa_aplicada").isNull());
        assertTrue(a.get("valor_considerado").isNull());
        assertEquals("DADO_INVALIDO", a.get("motivo").get("codigo").textValue());
    }

    @Test
    void saida_data_invalida_deixa_taxa_nula_ate_em_brl() throws IOException {
        JsonNode saida = saidaDe(entrada("",
                "{\"id\": \"a\", \"data\": \"31/07/2026\", \"categoria\": \"alimentacao\", \"valor\": 10.00}",
                "{\"id\": \"b\", \"data\": \"2026-07-10\", \"categoria\": \"alimentacao\", \"valor\": 10.00}"),
                motorDoEnvelope());

        JsonNode a = item(saida, "a");
        assertEquals("BRL", a.get("moeda").textValue());
        assertTrue(a.get("taxa_aplicada").isNull());
        assertEquals("DADO_INVALIDO", a.get("motivo").get("codigo").textValue());
        assertEquals("1.00", num(item(saida, "b").get("taxa_aplicada")));
    }

    @Test
    void saida_moeda_minuscula_sai_em_maiusculas() throws IOException {
        JsonNode saida = saidaDe(entrada("", EntradaDeTeste.despesa("a", "2026-07-14", "alimentacao", "10.00",
                "\"moeda\": \" eur \"", EntradaDeTeste.nota(true))), motorDoEnvelope());

        assertEquals("EUR", item(saida, "a").get("moeda").textValue());
        assertEquals("5.93", num(item(saida, "a").get("taxa_aplicada")));
    }

    @Test
    void saida_codigo_de_motivo_tem_a_taxa_de_cambio_ausente() {
        assertEquals("TAXA_DE_CAMBIO_AUSENTE", CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE.name());
    }
}
