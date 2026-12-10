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
 * Comando {@code calcular} (spec, seção 4; RN-001; DT-008 e DT-011). Chama
 * {@link Main#executar} com arquivos em um diretório temporário. Os esperados vêm
 * da spec 2.0: o exemplo oficial (total 351,43 sob o centro de custo que o arquivo traz,
 * e 815,43 sem centro de custo, tabelas 9.2 e 9.1), erro estrutural sem resultado e
 * código de saída 1, e UTF-8 na leitura e na gravação. A política é obrigatória (T-031).
 */
class CliCalcularTest {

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

    private Path escrever(String nome, String conteudo) throws IOException {
        Path arquivo = pasta.resolve(nome);
        Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
        return arquivo;
    }

    private static String entrada(String periodo, String... despesas) {
        return "{\"colaborador\": {\"id\": \"c-1\"}, \"periodo\": " + periodo + ", \"despesas\": ["
                + String.join(", ", despesas) + "]}";
    }

    /** A política do envelope (a v4): o comando exige o arquivo de política em toda execução. */
    private static final String POLITICA = "exemplos/envelope/politica-v4.json";

    private static final String JULHO = "{\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\","
            + " \"fim\": \"2026-07-31\"}";

    @Test
    void cli_calcular_exemplo_oficial_grava_resultado() throws IOException {
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", "exemplos/despesas-exemplo.json", "--politica", POLITICA, "--output", destino.toString());

        assertEquals(0, codigo, erro());
        assertEquals("", erro());
        String texto = Files.readString(destino, StandardCharsets.UTF_8);
        JsonNode resultado = LeitorJson.ler(texto);
        assertEquals("c-0417", resultado.get("colaborador_id").textValue());
        assertEquals("2026-07", resultado.get("competencia").textValue());
        // Tabela 9.2: o exemplo oficial sob CC-ENG-PLATAFORMA, o centro que o próprio arquivo traz.
        assertEquals("351.43", resultado.get("total_reembolsavel").decimalValue().toPlainString());
        assertEquals(14, resultado.get("itens").size());
        // O total e o valor lançado do d-011 saem escritos como na spec (2 casas e o original).
        assertTrue(texto.matches("(?s).*\"total_reembolsavel\"\\s*:\\s*351\\.43\\b.*"), texto);
        assertTrue(texto.matches("(?s).*\"valor_lancado\"\\s*:\\s*33\\.333\\b.*"), texto);
        assertEquals("d-014", resultado.get("itens").get(13).get("id").textValue());
        assertEquals("aprovado", resultado.get("itens").get(13).get("status").textValue());
        assertEquals("v4", resultado.get("politica_aplicada").get("versao").textValue());
        assertEquals("CC-ENG-PLATAFORMA", resultado.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals("centro_custo", resultado.get("politica_aplicada").get("origem").textValue());
        assertTrue(bufferSaida.toString(StandardCharsets.UTF_8).contains(destino.toString()));
    }

    @Test
    void cli_exemplo_oficial_sem_centro_de_custo_total_815_43() throws IOException {
        // Tabela 9.1: a mesma entrada, sem centro_custo, vale a política padrão (os limites da v3).
        JsonNode raiz = LeitorJson.ler(Files.readString(Path.of("exemplos", "despesas-exemplo.json"),
                StandardCharsets.UTF_8));
        ((com.fasterxml.jackson.databind.node.ObjectNode) raiz.get("colaborador")).remove("centro_custo");
        Path origem = escrever("sem-centro.json", raiz.toString());
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--output", destino.toString());

        assertEquals(0, codigo, erro());
        JsonNode resultado = LeitorJson.ler(Files.readString(destino, StandardCharsets.UTF_8));
        assertEquals("815.43", resultado.get("total_reembolsavel").decimalValue().toPlainString());
        assertEquals("padrao", resultado.get("politica_aplicada").get("origem").textValue());
        assertTrue(resultado.get("politica_aplicada").get("centro_custo").isNull());
        assertEquals("aprovado_parcial", resultado.get("itens").get(13).get("status").textValue());
    }

    @Test
    void cli_erro_estrutural_sai_com_codigo_1_e_nao_cria_arquivo() throws IOException {
        // competencia 2026-08 com período de julho (RN-001): aborta.
        Path origem = escrever("entrada.json", entrada(
                "{\"competencia\": \"2026-08\", \"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}"));
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino), "nenhum resultado é produzido");
        assertFalse(erro().isBlank(), "o problema é informado em stderr");
        assertTrue(erro().contains("Período inválido"), erro());
        assertEquals("", bufferSaida.toString(StandardCharsets.UTF_8));
    }

    @Test
    void cli_erro_estrutural_nao_altera_arquivo_de_saida_existente() throws IOException {
        Path origem = escrever("entrada.json", "{\"despesas\": []}");
        Path destino = escrever("resultado.json", "conteudo anterior");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString());

        assertEquals(1, codigo);
        assertEquals("conteudo anterior", Files.readString(destino, StandardCharsets.UTF_8));
    }

    @Test
    void cli_arquivo_de_entrada_inexistente_falha() {
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", pasta.resolve("nao-existe.json").toString(),
                "--politica", POLITICA, "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino));
        assertFalse(erro().isBlank());
    }

    @Test
    void cli_json_ilegivel_falha_sem_criar_arquivo() throws IOException {
        Path origem = escrever("entrada.json", "{ isto nao e json");
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino));
        assertTrue(erro().contains("malformado"), erro());
    }

    @Test
    void cli_arquivo_vazio_falha_sem_criar_arquivo() throws IOException {
        Path origem = escrever("entrada.json", "");
        Path destino = pasta.resolve("resultado.json");

        assertEquals(1, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString()));
        assertFalse(Files.exists(destino));
    }

    @Test
    void cli_bytes_que_nao_sao_utf8_tornam_o_arquivo_ilegivel() throws IOException {
        // "ç" em Cp1252 (0xE7) sozinho não é UTF-8 válido.
        Path origem = pasta.resolve("entrada.json");
        Files.write(origem, new byte[] {'{', '"', 'a', '"', ':', '"', (byte) 0xE7, '"', '}'});
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString());

        assertEquals(1, codigo);
        assertFalse(Files.exists(destino));
        assertTrue(erro().contains("UTF-8"), erro());
    }

    @Test
    void cli_le_e_grava_em_utf8_com_acentos() throws IOException {
        // "alimentação" (com acento) não é reconhecida (RN-003) e a mensagem do motivo o repete.
        Path origem = escrever("entrada.json", entrada(JULHO,
                "{\"id\": \"d-é\", \"data\": \"2026-07-09\", \"categoria\": \"alimentação\", \"valor\": 10.00,"
                        + " \"fornecedor\": \"Pão de Açúcar\", \"descricao\": \"Café da manhã\"}"));
        Path destino = pasta.resolve("resultado.json");

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString());

        assertEquals(0, codigo, erro());
        byte[] bytes = Files.readAllBytes(destino);
        String texto = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(texto.contains("\"d-é\""), texto);
        assertTrue(texto.contains("alimentação"), texto);
        assertTrue(texto.contains("política"), texto);
        assertFalse(texto.contains("�"), "nenhum caractere trocado");
        // Os bytes do "ç" e do "ã" são os de UTF-8 (2 bytes cada), não os de Cp1252.
        assertTrue(contem(bytes, new byte[] {(byte) 0xC3, (byte) 0xA7, (byte) 0xC3, (byte) 0xA3}), "ção em UTF-8");
    }

    @Test
    void cli_lista_vazia_gera_total_zero() throws IOException {
        Path origem = escrever("entrada.json", entrada(JULHO));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(0, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString()));

        JsonNode resultado = LeitorJson.ler(Files.readString(destino, StandardCharsets.UTF_8));
        assertEquals("0.00", resultado.get("total_reembolsavel").decimalValue().toPlainString());
        assertEquals(0, resultado.get("itens").size());
    }

    @Test
    void cli_argumentos_em_qualquer_ordem() throws IOException {
        Path origem = escrever("entrada.json", entrada(JULHO));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(0, rodar("calcular", "--politica", POLITICA, "--output", destino.toString(), "--input", origem.toString()));
        assertTrue(Files.exists(destino));
    }

    @Test
    void cli_uso_invalido_sai_com_codigo_2_e_nao_cria_arquivo() throws IOException {
        Path origem = escrever("entrada.json", entrada(JULHO));
        Path destino = pasta.resolve("resultado.json");

        assertEquals(2, rodar());
        assertEquals(2, rodar("calcular"));
        assertEquals(2, rodar("calcular", "--input", origem.toString()));
        assertEquals(2, rodar("calcular", "--politica", POLITICA, "--output", destino.toString()));
        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--output"));
        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--politica", POLITICA, "--output", destino.toString(), "extra"));
        assertEquals(2, rodar("calcular", "--input", origem.toString(), "--input", origem.toString(),
                "--politica", POLITICA, "--output", destino.toString()));
        assertEquals(2, rodar("outro"));
        assertFalse(Files.exists(destino));
    }

    @Test
    void cli_saida_em_pasta_inexistente_falha() throws IOException {
        Path origem = escrever("entrada.json", entrada(JULHO));

        int codigo = rodar("calcular", "--input", origem.toString(), "--politica", POLITICA,
                "--output", pasta.resolve("nao-existe").resolve("r.json").toString());

        assertEquals(1, codigo);
        assertFalse(erro().isBlank());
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
