package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Orquestração do motor (T-017) sobre o exemplo oficial. O esperado é a tabela da
 * seção 9 da spec (status, valor aprovado e código de motivo de cada item), o total
 * 815,43 e a ordem e a posição dos itens. Nada aqui vem do comportamento do código.
 */
class ExemploOficialTest {

    private record Esperado(String id, Status status, String aprovado, CodigoMotivo motivo) {
    }

    /** A tabela da seção 9 da spec. */
    private static final List<Esperado> TABELA = List.of(
            new Esperado("d-001", Status.APROVADO_PARCIAL, "60.00", CodigoMotivo.LIMITE_DIARIO),
            new Esperado("d-002", Status.RECUSADO, "0.00", CodigoMotivo.LIMITE_DIARIO_ESGOTADO),
            new Esperado("d-003", Status.APROVADO_PARCIAL, "80.00", CodigoMotivo.LIMITE_DIARIO),
            new Esperado("d-004", Status.RECUSADO, "0.00", CodigoMotivo.SEM_NOTA_FISCAL),
            new Esperado("d-005", Status.RECUSADO, "0.00", CodigoMotivo.CATEGORIA_FORA_DA_POLITICA),
            new Esperado("d-006", Status.APROVADO, "54.90", CodigoMotivo.DENTRO_DO_LIMITE),
            new Esperado("d-007", Status.RECUSADO, "0.00", CodigoMotivo.DUPLICATA),
            new Esperado("d-008", Status.RECUSADO, "0.00", CodigoMotivo.FORA_DO_PERIODO),
            new Esperado("d-009", Status.IGNORADO, "0.00", CodigoMotivo.ESTORNO_IGNORADO),
            new Esperado("d-010", Status.APROVADO, "480.00", CodigoMotivo.DENTRO_DO_LIMITE),
            new Esperado("d-011", Status.APROVADO, "33.33", CodigoMotivo.DENTRO_DO_LIMITE),
            new Esperado("d-012", Status.APROVADO, "47.20", CodigoMotivo.DENTRO_DO_LIMITE),
            new Esperado("d-013", Status.RECUSADO, "0.00", CodigoMotivo.SEM_NOTA_FISCAL),
            new Esperado("d-014", Status.APROVADO_PARCIAL, "60.00", CodigoMotivo.LIMITE_DIARIO));

    private static ResultadoCalculo calcularOExemplo() throws IOException {
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        return new Motor().calcular(LeitorJson.ler(texto));
    }

    @Test
    void exemplo_oficial_resultado_por_item() throws IOException {
        ResultadoCalculo resultado = calcularOExemplo();

        assertEquals(TABELA.size(), resultado.itens().size());
        for (int i = 0; i < TABELA.size(); i++) {
            Esperado esperado = TABELA.get(i);
            ItemResultado item = resultado.itens().get(i);
            assertEquals(esperado.id(), item.id(), "id do item " + (i + 1));
            assertEquals(esperado.status(), item.status(), esperado.id() + " status");
            assertEquals(new BigDecimal(esperado.aprovado()), item.valorAprovado(), esperado.id() + " aprovado");
            assertEquals(esperado.motivo(), item.motivo().codigo(), esperado.id() + " motivo");
        }
    }

    @Test
    void exemplo_oficial_total_815_43() throws IOException {
        ResultadoCalculo resultado = calcularOExemplo();

        assertEquals(new BigDecimal("815.43"), resultado.totalReembolsavel());
        assertEquals("c-0417", resultado.colaboradorId());
        assertEquals(YearMonth.of(2026, 7), resultado.competencia());
    }

    @Test
    void exemplo_oficial_ordem_e_posicao_dos_itens() throws IOException {
        ResultadoCalculo resultado = calcularOExemplo();

        for (int i = 0; i < resultado.itens().size(); i++) {
            assertEquals(i + 1, resultado.itens().get(i).posicao());
            assertEquals(String.format("d-%03d", i + 1), resultado.itens().get(i).id());
        }
    }

    @Test
    void exemplo_oficial_todo_item_tem_motivo_com_codigo_mensagem_e_regra() throws IOException {
        // Seção 9: "Todo item traz um motivo com código, mensagem e regra."
        for (ItemResultado item : calcularOExemplo().itens()) {
            assertTrue(item.motivo().codigo() != null, item.id());
            assertTrue(!item.motivo().mensagem().isBlank(), item.id());
            assertTrue(item.motivo().regra().startsWith("RN-"), item.id());
        }
    }

    @Test
    void exemplo_oficial_valores_lancado_e_considerado_do_d011() throws IOException {
        // Seção 7: 33,333 → valor_lancado 33,333 (o original) e valor_considerado 33,33.
        ItemResultado d011 = calcularOExemplo().itens().get(10);

        assertEquals(new BigDecimal("33.333"), d011.valorLancado());
        assertEquals(new BigDecimal("33.33"), d011.valorConsiderado());
        assertEquals("alimentacao", calcularOExemplo().itens().get(13).categoria(), "d-014 sai normalizada");
    }

    @Test
    void exemplo_oficial_o_total_e_a_soma_dos_itens() throws IOException {
        ResultadoCalculo resultado = calcularOExemplo();

        BigDecimal soma = new BigDecimal("0.00");
        for (ItemResultado item : resultado.itens()) {
            soma = soma.add(item.valorAprovado());
        }
        assertEquals(soma, resultado.totalReembolsavel());
    }

    @Test
    void calcular_lista_vazia_gera_total_zero_sem_itens() {
        String json = "{\"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, \"despesas\": []}";

        ResultadoCalculo resultado = new Motor().calcular(LeitorJson.ler(json));

        assertEquals(new BigDecimal("0.00"), resultado.totalReembolsavel());
        assertTrue(resultado.itens().isEmpty());
    }

    @Test
    void calcular_erro_estrutural_nao_produz_resultado() {
        String json = "{\"periodo\": {\"competencia\": \"2026-08\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, \"despesas\": []}";

        assertThrows(ErroEstrutural.class, () -> new Motor().calcular(LeitorJson.ler(json)));
    }

    @Test
    void calcular_toda_despesa_termina_com_decisao() {
        // Uma despesa de cada tipo: nenhuma pode ficar sem motivo.
        String json = "{\"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, \"despesas\": [" + String.join(", ",
                EntradaDeTeste.despesa("a", "2026-07-03", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("t", "2026-07-03", "transporte_urbano", "10.00"),
                EntradaDeTeste.despesa("h", "2026-07-03", "hospedagem", "10.00"),
                EntradaDeTeste.despesa("x", "2026-07-03", "coworking", "10.00"),
                "7") + "]}";

        ResultadoCalculo resultado = new Motor().calcular(LeitorJson.ler(json));

        assertEquals(5, resultado.itens().size());
        assertEquals(new BigDecimal("30.00"), resultado.totalReembolsavel());
    }

    @Test
    void calcular_reproduz_o_exemplo_da_secao_4_da_spec_2_0() throws IOException {
        // O exemplo da spec 2.0: três despesas de alimentação, em 03/07 e 18/07, de um colaborador sem centro de
        // custo (vale a política padrão do arquivo da v4). O esperado é o JSON da spec.
        String entrada = "{\"colaborador\": {\"id\": \"c-0417\"}, \"periodo\": {\"competencia\": \"2026-07\","
                + " \"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}, \"despesas\": ["
                + EntradaDeTeste.despesa("d-001", "2026-07-03", "alimentacao", "72.50") + ", "
                + EntradaDeTeste.despesa("d-002", "2026-07-03", "alimentacao", "38.00") + ", "
                + EntradaDeTeste.despesa("d-012", "2026-07-18", "alimentacao", "47.20") + "]}";
        String esperado = """
                { "colaborador_id": "c-0417", "competencia": "2026-07", "total_reembolsavel": 107.20,
                  "politica_aplicada": { "versao": "v4", "vigencia": "2026-07-01", "centro_custo": null,
                                         "origem": "padrao" },
                  "itens": [
                    { "posicao": 1, "id": "d-001", "categoria": "alimentacao",
                      "valor_lancado": 72.50, "moeda": "BRL", "taxa_aplicada": 1.00, "valor_considerado": 72.50,
                      "valor_aprovado": 60.00, "status": "aprovado_parcial",
                      "motivo": { "codigo": "LIMITE_DIARIO", "regra": "RN-010",
                                  "mensagem": "Excedente de 12,50 cortado ao limite diário de 60,00" },
                      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
                    { "posicao": 2, "id": "d-002", "categoria": "alimentacao",
                      "valor_lancado": 38.00, "moeda": "BRL", "taxa_aplicada": 1.00, "valor_considerado": 38.00,
                      "valor_aprovado": 0.00, "status": "recusado",
                      "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "regra": "RN-010",
                                  "mensagem": "Limite diário de alimentação já consumido" },
                      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
                    { "posicao": 3, "id": "d-012", "categoria": "alimentacao",
                      "valor_lancado": 47.20, "moeda": "BRL", "taxa_aplicada": 1.00, "valor_considerado": 47.20,
                      "valor_aprovado": 47.20, "status": "aprovado",
                      "motivo": { "codigo": "DENTRO_DO_LIMITE", "regra": "RN-010",
                                  "mensagem": "Valor dentro do limite diário de 60,00" },
                      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } } ] }
                """;

        String saida = SerializadorResultado.serializar(
                new Motor(Rn014TabelaTest.politicaDoEnvelope()).calcular(LeitorJson.ler(entrada)));

        assertEquals(LeitorJson.ler(esperado), LeitorJson.ler(saida), saida);
    }
}
