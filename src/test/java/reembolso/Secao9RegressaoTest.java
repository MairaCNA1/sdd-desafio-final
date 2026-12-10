package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Regressão da seção 9 da spec 2.0 (T-032): as tabelas 9.1 a 9.4, item a item, pela linha de
 * comando e com os arquivos de {@code exemplos/}. Os esperados são copiados das tabelas da spec,
 * não do comportamento do código. Cada linha: id, status, aprovado, código do motivo.
 */
class Secao9RegressaoTest {

    private static final String EXEMPLO = "exemplos/despesas-exemplo.json";
    private static final String POLITICA = "exemplos/envelope/politica-v4.json";
    private static final String CAMBIO = "exemplos/envelope/cambio.json";
    private static final String ENVELOPE = "exemplos/envelope/despesas-envelope.json";
    private static final String CC_DESCONHECIDO = "exemplos/envelope/despesas-envelope-cc-desconhecido.json";

    @TempDir
    Path pasta;

    private JsonNode rodar(String entrada, boolean comCambio) throws IOException {
        Path destino = pasta.resolve("resultado-" + System.nanoTime() + ".json");
        ByteArrayOutputStream erro = new ByteArrayOutputStream();
        String[] args = comCambio
                ? new String[] {"calcular", "--input", entrada, "--politica", POLITICA, "--cambio", CAMBIO,
                        "--output", destino.toString()}
                : new String[] {"calcular", "--input", entrada, "--politica", POLITICA,
                        "--output", destino.toString()};
        int codigo = Main.executar(args, new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8),
                new PrintStream(erro, true, StandardCharsets.UTF_8));
        assertEquals(0, codigo, erro.toString(StandardCharsets.UTF_8));
        return LeitorJson.ler(Files.readString(destino, StandardCharsets.UTF_8));
    }

    private Path exemploSemCentroCusto() throws IOException {
        JsonNode raiz = LeitorJson.ler(Files.readString(Path.of(EXEMPLO), StandardCharsets.UTF_8));
        ((ObjectNode) raiz.get("colaborador")).remove("centro_custo");
        Path arquivo = pasta.resolve("sem-centro.json");
        Files.writeString(arquivo, raiz.toString(), StandardCharsets.UTF_8);
        return arquivo;
    }

    private static String num(JsonNode no) {
        return no.decimalValue().toPlainString();
    }

    private static void conferir(JsonNode resultado, String total, String[][] tabela) {
        JsonNode itens = resultado.get("itens");
        assertEquals(tabela.length, itens.size(), "quantidade de itens");
        for (int i = 0; i < tabela.length; i++) {
            JsonNode item = itens.get(i);
            String id = tabela[i][0];
            assertEquals(id, item.get("id").textValue(), "ordem da entrada na posição " + i);
            assertEquals(i + 1, item.get("posicao").intValue(), id);
            assertEquals(tabela[i][1], item.get("status").textValue(), id + " status");
            assertEquals(tabela[i][2], num(item.get("valor_aprovado")), id + " aprovado");
            assertEquals(tabela[i][3], item.get("motivo").get("codigo").textValue(), id + " motivo");
            assertTrue(item.has("moeda") && item.has("taxa_aplicada"), id + " traz moeda e taxa");
        }
        assertEquals(total, num(resultado.get("total_reembolsavel")), "total");
    }

    @Test
    void exemplo_oficial_sem_centro_custo_total_815_43() throws IOException {
        JsonNode r = rodar(exemploSemCentroCusto().toString(), false);
        assertEquals("padrao", r.get("politica_aplicada").get("origem").textValue());
        conferir(r, "815.43", new String[][] {
            {"d-001", "aprovado_parcial", "60.00", "LIMITE_DIARIO"},
            {"d-002", "recusado", "0.00", "LIMITE_DIARIO_ESGOTADO"},
            {"d-003", "aprovado_parcial", "80.00", "LIMITE_DIARIO"},
            {"d-004", "recusado", "0.00", "SEM_NOTA_FISCAL"},
            {"d-005", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
            {"d-006", "aprovado", "54.90", "DENTRO_DO_LIMITE"},
            {"d-007", "recusado", "0.00", "DUPLICATA"},
            {"d-008", "recusado", "0.00", "FORA_DO_PERIODO"},
            {"d-009", "ignorado", "0.00", "ESTORNO_IGNORADO"},
            {"d-010", "aprovado", "480.00", "DENTRO_DO_LIMITE"},
            {"d-011", "aprovado", "33.33", "DENTRO_DO_LIMITE"},
            {"d-012", "aprovado", "47.20", "DENTRO_DO_LIMITE"},
            {"d-013", "recusado", "0.00", "SEM_NOTA_FISCAL"},
            {"d-014", "aprovado_parcial", "60.00", "LIMITE_DIARIO"},
        });
    }

    @Test
    void exemplo_oficial_cc_eng_plataforma_total_351_43() throws IOException {
        JsonNode r = rodar(EXEMPLO, false);
        assertEquals("CC-ENG-PLATAFORMA", r.get("politica_aplicada").get("centro_custo").textValue());
        assertEquals("centro_custo", r.get("politica_aplicada").get("origem").textValue());
        conferir(r, "351.43", new String[][] {
            {"d-001", "aprovado", "72.50", "DENTRO_DO_LIMITE"},
            {"d-002", "aprovado_parcial", "2.50", "LIMITE_DIARIO"},
            {"d-003", "aprovado_parcial", "80.00", "LIMITE_DIARIO"},
            {"d-004", "recusado", "0.00", "SEM_NOTA_FISCAL"},
            {"d-005", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
            {"d-006", "aprovado", "54.90", "DENTRO_DO_LIMITE"},
            {"d-007", "recusado", "0.00", "DUPLICATA"},
            {"d-008", "recusado", "0.00", "FORA_DO_PERIODO"},
            {"d-009", "ignorado", "0.00", "ESTORNO_IGNORADO"},
            {"d-010", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
            {"d-011", "aprovado", "33.33", "DENTRO_DO_LIMITE"},
            {"d-012", "aprovado", "47.20", "DENTRO_DO_LIMITE"},
            {"d-013", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
            {"d-014", "aprovado", "61.00", "DENTRO_DO_LIMITE"},
        });
    }

    @Test
    void envelope_cc_comercial_resultado_por_item_total_1948_26() throws IOException {
        JsonNode r = rodar(ENVELOPE, true);
        conferir(r, "1948.26", new String[][] {
            {"e-001", "aprovado_parcial", "300.00", "LIMITE_DIARIO"},
            {"e-002", "aprovado_parcial", "90.00", "LIMITE_DIARIO"},
            {"e-003", "aprovado", "85.26", "DENTRO_DO_LIMITE"},
            {"e-004", "aprovado_parcial", "90.00", "LIMITE_DIARIO"},
            {"e-005", "recusado", "0.00", "SEM_NOTA_FISCAL"},
            {"e-006", "recusado", "0.00", "TAXA_DE_CAMBIO_AUSENTE"},
            {"e-007", "aprovado", "1200.00", "DENTRO_DO_LIMITE"},
            {"e-008", "aprovado", "95.00", "DENTRO_DO_LIMITE"},
            {"e-009", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
            {"e-010", "aprovado", "88.00", "DENTRO_DO_LIMITE"},
        });
        String[] considerados = {"340.00", "130.46", "85.26", "178.80", "220.00", null, "1200.00", "95.00",
            "120.00", "88.00"};
        for (int i = 0; i < considerados.length; i++) {
            JsonNode v = r.get("itens").get(i).get("valor_considerado");
            if (considerados[i] == null) {
                assertTrue(v.isNull(), "e-006 sem valor considerado");
            } else {
                assertEquals(considerados[i], num(v), "valor considerado do item " + (i + 1));
            }
        }
    }

    @Test
    void envelope_cc_desconhecido_resultado_por_item_total_373_76() throws IOException {
        JsonNode r = rodar(CC_DESCONHECIDO, true);
        assertEquals("padrao", r.get("politica_aplicada").get("origem").textValue());
        conferir(r, "373.76", new String[][] {
            {"f-001", "aprovado", "58.00", "DENTRO_DO_LIMITE"},
            {"f-002", "aprovado_parcial", "250.00", "LIMITE_HOSPEDAGEM"},
            {"f-003", "recusado", "0.00", "CATEGORIA_FORA_DA_POLITICA"},
            {"f-004", "aprovado", "65.76", "DENTRO_DO_LIMITE"},
        });
        String[] considerados = {"58.00", "310.00", "190.00", "65.76"};
        for (int i = 0; i < considerados.length; i++) {
            assertEquals(considerados[i], num(r.get("itens").get(i).get("valor_considerado")), "f-00" + (i + 1));
        }
    }

    @Test
    void envelope_sem_cambio_so_brl_e_calculada() throws IOException {
        JsonNode r = rodar(ENVELOPE, false);
        for (JsonNode item : r.get("itens")) {
            boolean estrangeira = !"BRL".equals(item.get("moeda").textValue());
            if (estrangeira) {
                assertEquals("TAXA_DE_CAMBIO_AUSENTE", item.get("motivo").get("codigo").textValue(),
                        item.get("id").textValue());
                assertEquals("recusado", item.get("status").textValue());
                assertEquals("0.00", num(item.get("valor_aprovado")));
                assertTrue(item.get("valor_considerado").isNull());
            }
        }
        // Os itens em BRL (e-001, e-007, e-008, e-009 e e-010) mantêm a decisão da tabela 9.3.
        JsonNode itens = r.get("itens");
        assertEquals("300.00", num(itens.get(0).get("valor_aprovado")));
        assertEquals("1200.00", num(itens.get(6).get("valor_aprovado")));
        assertEquals("95.00", num(itens.get(7).get("valor_aprovado")));
        assertEquals("CATEGORIA_FORA_DA_POLITICA", itens.get(8).get("motivo").get("codigo").textValue());
        assertEquals("88.00", num(itens.get(9).get("valor_aprovado")));
        // 300,00 + 1.200,00 + 95,00 + 88,00, as linhas em BRL da tabela 9.3.
        assertEquals("1683.00", num(r.get("total_reembolsavel")));
    }
}
