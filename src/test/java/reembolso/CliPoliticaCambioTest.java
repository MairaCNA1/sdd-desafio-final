package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * O comando {@code calcular} com {@code --politica} (obrigatório) e {@code --cambio} (opcional)
 * (T-031, spec 2.0 seção 4, RN-001, RN-014, RN-015, DT-008 e DT-014). Os esperados vêm da spec:
 * código 2 para uso inválido, código 1 para erro estrutural sem criar nem alterar a saída, e as
 * tabelas 9.3 e 9.4 para os arquivos do envelope.
 */
class CliPoliticaCambioTest {

    private static final String POLITICA = "exemplos/envelope/politica-v4.json";
    private static final String CAMBIO = "exemplos/envelope/cambio.json";
    private static final String ENVELOPE = "exemplos/envelope/despesas-envelope.json";
    private static final String CC_DESCONHECIDO = "exemplos/envelope/despesas-envelope-cc-desconhecido.json";

    private static final String JULHO = "{\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\","
            + " \"fim\": \"2026-07-31\"}";

    @TempDir
    Path pasta;

    private final ByteArrayOutputStream bufferSaida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream bufferErro = new ByteArrayOutputStream();

    private int rodar(String... args) {
        return Main.executar(args,
                new PrintStream(bufferSaida, true, StandardCharsets.UTF_8),
                new PrintStream(bufferErro, true, StandardCharsets.UTF_8));
    }

    private String erro() {
        return bufferErro.toString(StandardCharsets.UTF_8);
    }

    private String saida() {
        return bufferSaida.toString(StandardCharsets.UTF_8);
    }

    private Path escrever(String nome, String conteudo) throws IOException {
        Path arquivo = pasta.resolve(nome);
        Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
        return arquivo;
    }

    private JsonNode ler(Path arquivo) throws IOException {
        return LeitorJson.ler(Files.readString(arquivo, StandardCharsets.UTF_8));
    }

    private static String entrada(String colaborador, String... despesas) {
        return "{" + colaborador + "\"periodo\": " + JULHO + ", \"despesas\": [" + String.join(", ", despesas) + "]}";
    }

    private static String num(JsonNode no) {
        return no.decimalValue().toPlainString();
    }

    // ---- --politica é obrigatória ----

    @Test
    void cli_politica_e_obrigatoria() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--output", destino.toString());

        assertEquals(2, codigo, "sem --politica é uso inválido");
        assertFalse(Files.exists(destino), "nada é gravado");
        assertTrue(erro().contains("--politica"), erro());
        assertEquals("", saida());
    }

    @Test
    void cli_politica_sem_valor_ou_repetida_e_uso_invalido() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--output", destino.toString(),
                "--politica"));
        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--politica", POLITICA, "--output", destino.toString()));
        assertFalse(Files.exists(destino));
    }

    @Test
    void cli_politica_inexistente_falha() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(),
                "--politica", pasta.resolve("nao-existe.json").toString(), "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino));
        assertTrue(erro().contains("política"), erro());
        assertTrue(erro().contains("nao-existe.json"), "a mensagem diz qual arquivo: " + erro());
    }

    @Test
    void cli_politica_invalida_sai_com_codigo_1_e_nao_cria_arquivo() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path semPadrao = escrever("politica.json", "{\"centros_custo\": {}, \"nota_fiscal_obrigatoria_acima_de\": 100,"
                + " \"acrescimo_em_viagem_percentual\": 50}");
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", semPadrao.toString(),
                "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino), "nenhum resultado é produzido");
        assertTrue(erro().contains("padrao"), erro());
        assertEquals("", saida());
    }

    @Test
    void cli_politica_invalida_nao_altera_a_saida_existente() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path malformada = escrever("politica.json", "{ isto nao e json");
        Path destino = escrever("resultado.json", "conteudo anterior");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", malformada.toString(),
                "--output", destino.toString());

        assertEquals(1, codigo);
        assertEquals("conteudo anterior", Files.readString(destino, StandardCharsets.UTF_8));
    }

    @Test
    void cli_politica_com_limite_negativo_ou_periodicidade_desconhecida_aborta() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        String base = "{\"padrao\": {\"alimentacao\": {\"limite\": %s, \"periodicidade\": \"%s\"}},"
                + " \"centros_custo\": {}, \"nota_fiscal_obrigatoria_acima_de\": 100,"
                + " \"acrescimo_em_viagem_percentual\": 50}";
        Path destino = pasta.resolve("resultado.json");

        Path negativo = escrever("p1.json", base.formatted("-1", "dia"));
        Path mensal = escrever("p2.json", base.formatted("60", "mes"));

        assertEquals(1, rodar("calcular", "--input", origem.toString(), "--politica", negativo.toString(),
                "--output", destino.toString()));
        assertEquals(1, rodar("calcular", "--input", origem.toString(), "--politica", mensal.toString(),
                "--output", destino.toString()));
        assertFalse(Files.exists(destino));
    }

    // ---- --cambio é opcional ----

    @Test
    void cli_cambio_e_opcional() throws IOException {
        Path origem = escrever("entrada.json", entrada("",
                EntradaDeTeste.despesa("a", "2026-07-14", "alimentacao", "10.00", EntradaDeTeste.nota(true))));
        Path semCambio = pasta.resolve("sem.json");
        Path comCambio = pasta.resolve("com.json");

        assertEquals(0, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--output", semCambio.toString()), erro());
        assertEquals(0, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", CAMBIO, "--output", comCambio.toString()), erro());

        assertEquals("10.00", num(ler(semCambio).get("total_reembolsavel")), "BRL não precisa de câmbio");
        assertEquals("10.00", num(ler(comCambio).get("total_reembolsavel")));
    }

    @Test
    void cli_sem_cambio_so_brl_e_calculada() throws IOException {
        Path origem = escrever("entrada.json", entrada("",
                EntradaDeTeste.despesa("eur", "2026-07-14", "alimentacao", "10.00", "\"moeda\": \"EUR\""),
                EntradaDeTeste.despesa("brl", "2026-07-14", "alimentacao", "10.00")));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(0, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--output", destino.toString()), erro());

        JsonNode itens = ler(destino).get("itens");
        assertEquals("TAXA_DE_CAMBIO_AUSENTE", itens.get(0).get("motivo").get("codigo").textValue());
        assertEquals("aprovado", itens.get(1).get("status").textValue());
    }

    @Test
    void cli_com_cambio_converte_a_moeda_estrangeira() throws IOException {
        Path origem = escrever("entrada.json", entrada("",
                EntradaDeTeste.despesa("eur", "2026-07-14", "alimentacao", "10.00", "\"moeda\": \"EUR\"")));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(0, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", CAMBIO, "--output", destino.toString()), erro());

        JsonNode item = ler(destino).get("itens").get(0);
        assertEquals("59.30", num(item.get("valor_considerado")));
        assertEquals("5.93", num(item.get("taxa_aplicada")));
        assertEquals("EUR", item.get("moeda").textValue());
    }

    @Test
    void cli_cambio_sem_valor_ou_repetido_e_uso_invalido() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--output", destino.toString(), "--cambio"));
        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", CAMBIO, "--cambio", CAMBIO, "--output", destino.toString()));
        assertFalse(Files.exists(destino));
    }

    @Test
    void cli_cambio_inexistente_falha() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", pasta.resolve("sem-cambio.json").toString(), "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino));
        assertTrue(erro().contains("câmbio"), erro());
        assertTrue(erro().contains("sem-cambio.json"), erro());
    }

    @Test
    void cli_cambio_invalido_sai_com_codigo_1_e_nao_cria_arquivo() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path taxaZero = escrever("cambio.json", "{\"taxas\": {\"2026-07-14\": {\"EUR\": 0}}}");
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", taxaZero.toString(), "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino), "nenhum resultado é produzido");
        assertTrue(erro().contains("maior que 0"), erro());
        assertEquals("", saida());
    }

    @Test
    void cli_cambio_invalido_nao_altera_a_saida_existente() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path repetido = escrever("cambio.json", "{\"taxas\": {\"2026-07-14\": {\"usd\": 5.4, \"USD\": 5.5}}}");
        Path destino = escrever("resultado.json", "conteudo anterior");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", repetido.toString(), "--output", destino.toString());

        assertEquals(1, codigo);
        assertEquals("conteudo anterior", Files.readString(destino, StandardCharsets.UTF_8));
    }

    @Test
    void cli_arquivo_de_cambio_invalido_so_importa_quando_informado() throws IOException {
        // O câmbio é opcional: sem --cambio, um arquivo ruim no disco não é lido.
        Path origem = escrever("entrada.json", entrada(""));
        escrever("cambio.json", "{ isto nao e json");
        Path destino = pasta.resolve("resultado.json");

        assertEquals(0, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--output", destino.toString()), erro());
    }

    // ---- ajuda e codificação ----

    @Test
    void cli_help_lista_politica_e_cambio() {
        int codigo = rodar("--help");

        assertEquals(0, codigo);
        assertTrue(saida().contains("--politica"), saida());
        assertTrue(saida().contains("--cambio"), saida());
        assertTrue(saida().contains("--input"), saida());
        assertTrue(saida().contains("--output"), saida());
        assertTrue(saida().contains("opcional"), "a ajuda diz que o câmbio é opcional: " + saida());
    }

    @Test
    void cli_uso_invalido_lembra_os_argumentos_novos() {
        assertEquals(2, rodar("calcular", "--input", "x"));
        assertTrue(erro().contains("--politica"), erro());
        assertTrue(erro().contains("--cambio"), erro());
    }

    @Test
    void cli_le_politica_e_cambio_em_utf8() throws IOException {
        // Centro de custo e observações com acento: precisam sobreviver à leitura em UTF-8.
        Path politica = escrever("politica.json", """
                {"versao": "v4-ação", "vigencia": "2026-07-01", "moeda_base": "BRL",
                 "padrao": {"alimentacao": {"limite": 60.00, "periodicidade": "dia", "observacao": "não"}},
                 "centros_custo": {"CC-AÇÃO": {"alimentacao": {"limite": 90.00, "periodicidade": "dia"}}},
                 "nota_fiscal_obrigatoria_acima_de": 100.00, "acrescimo_em_viagem_percentual": 50}""");
        Path cambio = escrever("cambio.json", "{\"fonte\": \"Cotações do câmbio\", \"observacao\": \"útil\","
                + " \"taxas\": {\"2026-07-14\": {\"EUR\": 5.93}}}");
        Path origem = escrever("entrada.json", entrada("\"colaborador\": {\"id\": \"c-ç\", \"centro_custo\": \"cc-ação\"}, ",
                EntradaDeTeste.despesa("d-é", "2026-07-14", "alimentacao", "10.00", "\"moeda\": \"EUR\"")));
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", politica.toString(),
                "--cambio", cambio.toString(), "--output", destino.toString());

        assertEquals(0, codigo, erro());
        byte[] bytes = Files.readAllBytes(destino);
        JsonNode resultado = LeitorJson.ler(new String(bytes, StandardCharsets.UTF_8));
        assertEquals("v4-ação", resultado.get("politica_aplicada").get("versao").textValue());
        assertEquals("cc-ação", resultado.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals("centro_custo", resultado.get("politica_aplicada").get("origem").textValue());
        assertEquals("59.30", num(resultado.get("itens").get(0).get("valor_considerado")));
        assertEquals("c-ç", resultado.get("colaborador_id").textValue());
        // "ç" e "ã" saem em UTF-8 (2 bytes cada), não em Cp1252.
        assertTrue(contem(bytes, new byte[] {(byte) 0xC3, (byte) 0xA7}), "ç em UTF-8");
        assertTrue(contem(bytes, new byte[] {(byte) 0xC3, (byte) 0xA3}), "ã em UTF-8");
    }

    @Test
    void cli_politica_ou_cambio_que_nao_sao_utf8_tornam_o_arquivo_ilegivel() throws IOException {
        Path origem = escrever("entrada.json", entrada(""));
        Path cp1252 = pasta.resolve("politica.json");
        Files.write(cp1252, new byte[] {'{', '"', 'v', '"', ':', '"', (byte) 0xE7, '"', '}'});
        Path cambioCp1252 = pasta.resolve("cambio.json");
        Files.write(cambioCp1252, new byte[] {'{', '"', 'f', '"', ':', '"', (byte) 0xE7, '"', '}'});
        Path destino = pasta.resolve("resultado.json");

        assertEquals(1, rodar("calcular", "--input", origem.toString(), "--politica", cp1252.toString(),
                "--output", destino.toString()));
        assertTrue(erro().contains("UTF-8"), erro());
        assertEquals(1, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--cambio", cambioCp1252.toString(), "--output", destino.toString()));
        assertFalse(Files.exists(destino));
    }

    // ---- os arquivos do envelope, ponta a ponta pela linha de comando ----

    @Test
    void cli_envelope_cc_comercial_total_1948_26() throws IOException {
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", ENVELOPE, "--politica", POLITICA, "--cambio", CAMBIO,
                "--output", destino.toString());

        assertEquals(0, codigo, erro());
        JsonNode resultado = ler(destino);
        assertEquals("1948.26", num(resultado.get("total_reembolsavel")));
        assertEquals("CC-COMERCIAL", resultado.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals(10, resultado.get("itens").size());
    }

    @Test
    void cli_envelope_cc_desconhecido_total_373_76() throws IOException {
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", CC_DESCONHECIDO, "--politica", POLITICA, "--cambio", CAMBIO,
                "--output", destino.toString());

        assertEquals(0, codigo, erro());
        JsonNode resultado = ler(destino);
        assertEquals("373.76", num(resultado.get("total_reembolsavel")));
        assertEquals("CC-SUPORTE-N2", resultado.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals("padrao", resultado.get("politica_aplicada").get("origem").textValue());
    }

    @Test
    void cli_argumentos_do_comando_em_qualquer_ordem() throws IOException {
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--cambio", CAMBIO, "--output", destino.toString(),
                "--politica", POLITICA, "--input", CC_DESCONHECIDO);

        assertEquals(0, codigo, erro());
        assertEquals("373.76", num(ler(destino).get("total_reembolsavel")));
    }

    private static boolean contem(byte[] palheiro, byte[] agulha) {
        for (int i = 0; i + agulha.length <= palheiro.length; i++) {
            boolean igual = true;
            for (int j = 0; j < agulha.length; j++) {
                if (palheiro[i + j] != agulha[j]) {
                    igual = false;
                    break;
                }
            }
            if (igual) {
                return true;
            }
        }
        return false;
    }
}
