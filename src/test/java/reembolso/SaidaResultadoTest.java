package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Estrutura e serialização do resultado (T-006): spec, seção 4, AMB-014, D-004
 * (P3) e D-007. Os resultados esperados vêm da seção 4 da spec, em especial do
 * exemplo de saída dela.
 */
class SaidaResultadoTest {

    private static final YearMonth JULHO = YearMonth.of(2026, 7);
    private static final Pattern NOTACAO_CIENTIFICA = Pattern.compile("[0-9][eE][+-]?[0-9]");

    private static BigDecimal bd(String valor) {
        return valor == null ? null : new BigDecimal(valor);
    }

    private static Motivo motivo(CodigoMotivo codigo, String regra, String mensagem) {
        return new Motivo(codigo, regra, mensagem);
    }

    /** Um item aprovado simples, para os testes que olham só o formato. */
    private static ItemResultado aprovado(int posicao, String id, String lancado, String considerado,
            String aprovado) {
        return new ItemResultado(posicao, id, "alimentacao", bd(lancado), bd(considerado), bd(aprovado),
                Status.APROVADO, motivo(CodigoMotivo.DENTRO_DO_LIMITE, "RN-010", "Valor dentro do limite"), null);
    }

    private static String serializar(String total, ItemResultado... itens) {
        return SerializadorResultado.serializar(
                new ResultadoCalculo("c-0417", JULHO, bd(total), Arrays.asList(itens)));
    }

    private static JsonNode lerSaida(String texto) {
        return LeitorJson.ler(texto);
    }

    // ---- Os testes previstos na T-006 ----

    @Test
    void saida_numeros_sempre_com_duas_casas_no_texto() {
        // BigDecimal sem casas, ou com uma, sai com 2 casas. Zero sai 0.00.
        String texto = serializar("60",
                new ItemResultado(1, "d-001", "alimentacao", bd("72.5"), bd("72.5"), bd("60"),
                        Status.APROVADO_PARCIAL, motivo(CodigoMotivo.LIMITE_DIARIO, "RN-010", "Excedente cortado"),
                        new Detalhes.LimiteDiario(bd("60"), false)),
                new ItemResultado(2, "d-002", "alimentacao", bd("38.00"), bd("38.00"), bd("0"),
                        Status.RECUSADO, motivo(CodigoMotivo.LIMITE_DIARIO_ESGOTADO, "RN-010", "Esgotado"), null));

        assertTrue(texto.contains("\"total_reembolsavel\": 60.00"), texto);
        assertTrue(texto.contains("\"valor_considerado\": 72.50"), texto);
        assertTrue(texto.contains("\"valor_aprovado\": 60.00"), texto);
        assertTrue(texto.contains("\"valor_aprovado\": 0.00"), texto);
        assertTrue(texto.contains("\"limite_aplicado\": 60.00"), texto);

        // O total zero também sai com 2 casas.
        assertTrue(serializar("0").contains("\"total_reembolsavel\": 0.00"));
        // Os valores são números JSON, e não texto.
        assertTrue(lerSaida(texto).get("total_reembolsavel").isNumber());
    }

    @Test
    void saida_valor_lancado_preserva_o_original_com_no_minimo_duas_casas() {
        // D-007: 33,333 sai 33,333 (o original). 100 sai 100,00. 72,5 sai 72,50.
        String texto = serializar("0.00",
                aprovado(1, "d-011", "33.333", "33.33", "33.33"),
                aprovado(2, "d-a", "100", "100.00", "100.00"),
                aprovado(3, "d-b", "72.5", "72.50", "72.50"),
                aprovado(4, "d-c", "72.50", "72.50", "72.50"),
                aprovado(5, "d-d", "10.0050000000000000001", "10.01", "10.01"));

        JsonNode itens = lerSaida(texto).get("itens");
        assertEquals("33.333", itens.get(0).get("valor_lancado").decimalValue().toPlainString());
        assertEquals("33.33", itens.get(0).get("valor_considerado").decimalValue().toPlainString());
        assertEquals("100.00", itens.get(1).get("valor_lancado").decimalValue().toPlainString());
        assertEquals("72.50", itens.get(2).get("valor_lancado").decimalValue().toPlainString());
        assertEquals("72.50", itens.get(3).get("valor_lancado").decimalValue().toPlainString());
        // Não arredonda: um decimal longo sai idêntico.
        assertEquals("10.0050000000000000001", itens.get(4).get("valor_lancado").decimalValue().toPlainString());
        // E o texto escrito tem as casas, não só o valor depois de lido.
        assertTrue(texto.contains("\"valor_lancado\": 33.333"), texto);
        assertTrue(texto.contains("\"valor_lancado\": 100.00"), texto);
        assertTrue(texto.contains("\"valor_lancado\": 72.50"), texto);
    }

    @Test
    void saida_sem_notacao_cientifica() {
        // 1E+3 tem escala negativa, e 0E-10 é um zero com 10 casas: nenhum sai com expoente.
        String texto = serializar("12345678901234567890.12",
                aprovado(1, "d-1", "1E+3", "1000.00", "1000.00"),
                aprovado(2, "d-2", "1E+10", "10000000000.00", "10000000000.00"),
                aprovado(3, "d-3", "0E-10", "0.00", "0.00"),
                aprovado(4, "d-4", "0.0000001", "0.00", "0.00"));

        assertFalse(NOTACAO_CIENTIFICA.matcher(texto).find(), texto);
        assertTrue(texto.contains("\"total_reembolsavel\": 12345678901234567890.12"), texto);
        assertTrue(texto.contains("\"valor_lancado\": 1000.00"), texto);
        assertTrue(texto.contains("\"valor_lancado\": 10000000000.00"), texto);
        assertTrue(texto.contains("\"valor_lancado\": 0.0000000000"), texto);
        assertTrue(texto.contains("\"valor_lancado\": 0.0000001"), texto);
    }

    @Test
    void saida_campos_ausentes_saem_nulos() {
        // Item sem id e sem valor (RN-001): id, valor_lancado e valor_considerado saem nulos.
        List<Item> itens = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"data\": \"2026-07-03\", \"categoria\": \"ALIMENTACAO\"}]"));
        ItemResultado resultado = ItemResultado.deItemInvalido(itens.get(0));

        String texto = serializar("0.00", resultado);
        JsonNode item = lerSaida(texto).get("itens").get(0);

        assertTrue(texto.contains("\"id\": null"), texto);
        assertTrue(item.has("id") && item.get("id").isNull());
        assertTrue(item.has("valor_lancado") && item.get("valor_lancado").isNull());
        assertTrue(item.has("valor_considerado") && item.get("valor_considerado").isNull());
        // A categoria, quando existe, sai normalizada.
        assertEquals("alimentacao", item.get("categoria").textValue());
        // Item DADO_INVALIDO: recusado, 0,00, e a mensagem diz qual campo falhou.
        assertEquals("recusado", item.get("status").textValue());
        assertEquals("0.00", item.get("valor_aprovado").decimalValue().toPlainString());
        assertEquals("DADO_INVALIDO", item.get("motivo").get("codigo").textValue());
        assertEquals("RN-001", item.get("motivo").get("regra").textValue());
        assertEquals("Campo obrigatório ausente: id", item.get("motivo").get("mensagem").textValue());
    }

    @Test
    void saida_item_sem_categoria_tem_categoria_nula() {
        List<Item> itens = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"valor\": 10}]"));
        JsonNode item = lerSaida(serializar("0.00", ItemResultado.deItemInvalido(itens.get(0))))
                .get("itens").get(0);

        assertTrue(item.has("categoria") && item.get("categoria").isNull());
        // O valor válido continua aparecendo.
        assertEquals("10.00", item.get("valor_lancado").decimalValue().toPlainString());
    }

    @Test
    void saida_colaborador_id_nulo_quando_ausente() {
        String texto = SerializadorResultado.serializar(new ResultadoCalculo(null, JULHO, bd("0.00"), List.of()));
        JsonNode saida = lerSaida(texto);

        assertTrue(texto.contains("\"colaborador_id\": null"), texto);
        assertTrue(saida.has("colaborador_id") && saida.get("colaborador_id").isNull());
    }

    @Test
    void saida_colaborador_id_vem_da_entrada_so_quando_e_texto() {
        // Spec, seção 4 e RN-001: ausente, não objeto, id ausente ou id que não é texto geram nulo.
        assertNull(colaboradorIdDe("{\"periodo\": {}}"));
        assertNull(colaboradorIdDe("{\"colaborador\": null}"));
        assertNull(colaboradorIdDe("{\"colaborador\": \"abc\"}"));
        assertNull(colaboradorIdDe("{\"colaborador\": 7}"));
        assertNull(colaboradorIdDe("{\"colaborador\": []}"));
        assertNull(colaboradorIdDe("{\"colaborador\": {\"nome\": \"Marina\"}}"));
        assertNull(colaboradorIdDe("{\"colaborador\": {\"id\": null}}"));
        assertNull(colaboradorIdDe("{\"colaborador\": {\"id\": 417}}"));
        assertNull(colaboradorIdDe("{\"colaborador\": {\"id\": true}}"));
        // Texto é copiado, inclusive o vazio.
        assertEquals("c-0417", colaboradorIdDe("{\"colaborador\": {\"id\": \"c-0417\"}}"));
        assertEquals("", colaboradorIdDe("{\"colaborador\": {\"id\": \"\"}}"));
    }

    private static String colaboradorIdDe(String json) {
        return ValidadorEntrada.lerColaboradorId(LeitorJson.ler(json));
    }

    @Test
    void saida_itens_na_ordem_da_entrada_com_posicao() {
        String texto = serializar("0.00",
                aprovado(1, "d-001", "10", "10.00", "10.00"),
                aprovado(2, "d-002", "20", "20.00", "20.00"),
                aprovado(3, "d-012", "30", "30.00", "30.00"));
        JsonNode itens = lerSaida(texto).get("itens");

        assertEquals(3, itens.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(i + 1, itens.get(i).get("posicao").intValue());
        }
        assertEquals("d-001", itens.get(0).get("id").textValue());
        assertEquals("d-002", itens.get(1).get("id").textValue());
        assertEquals("d-012", itens.get(2).get("id").textValue());
    }

    @Test
    void saida_posicao_aparece_mesmo_com_id_nulo() {
        List<Item> itens = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"data\": \"2026-07-03\", \"categoria\": \"x\", \"valor\": 1},"
                        + " {\"data\": \"2026-07-03\", \"categoria\": \"x\", \"valor\": 1}]"));
        JsonNode saida = lerSaida(serializar("0.00",
                ItemResultado.deItemInvalido(itens.get(0)), ItemResultado.deItemInvalido(itens.get(1))));

        assertEquals(1, saida.get("itens").get(0).get("posicao").intValue());
        assertEquals(2, saida.get("itens").get(1).get("posicao").intValue());
    }

    @Test
    void saida_motivo_sempre_presente() {
        // Todos os status, inclusive o aprovado, trazem motivo com código, regra e mensagem.
        String texto = serializar("0.00",
                new ItemResultado(1, "a", "alimentacao", bd("10"), bd("10.00"), bd("10.00"), Status.APROVADO,
                        motivo(CodigoMotivo.DENTRO_DO_LIMITE, "RN-010", "dentro"), null),
                new ItemResultado(2, "b", "alimentacao", bd("90"), bd("90.00"), bd("60.00"),
                        Status.APROVADO_PARCIAL, motivo(CodigoMotivo.LIMITE_DIARIO, "RN-010", "cortado"), null),
                new ItemResultado(3, "c", "coworking", bd("89"), bd("89.00"), bd("0.00"), Status.RECUSADO,
                        motivo(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, "RN-005", "fora"), null),
                new ItemResultado(4, "d", "alimentacao", bd("-45"), bd("-45.00"), bd("0.00"), Status.IGNORADO,
                        motivo(CodigoMotivo.ESTORNO_IGNORADO, "RN-004", "estorno"), null));
        JsonNode itens = lerSaida(texto).get("itens");

        for (JsonNode item : itens) {
            JsonNode motivo = item.get("motivo");
            assertNotNull(motivo, "todo item tem motivo");
            assertTrue(motivo.get("codigo").isTextual());
            assertTrue(motivo.get("regra").isTextual());
            assertTrue(motivo.get("mensagem").isTextual());
        }
        assertEquals("DENTRO_DO_LIMITE", itens.get(0).get("motivo").get("codigo").textValue());
        assertEquals("aprovado", itens.get(0).get("status").textValue());
        assertEquals("ignorado", itens.get(3).get("status").textValue());
        assertEquals("ESTORNO_IGNORADO", itens.get(3).get("motivo").get("codigo").textValue());
    }

    @Test
    void saida_detalhes_de_hospedagem_e_de_alimentacao() {
        // Spec, seção 4 (P3): alimentação e transporte têm limite_aplicado e dia_de_viagem;
        // hospedagem tem limite_aplicado (o teto N x 250,00) e diarias_consideradas (o N).
        String texto = serializar("0.00",
                new ItemResultado(1, "d-001", "alimentacao", bd("72.50"), bd("72.50"), bd("60.00"),
                        Status.APROVADO_PARCIAL, motivo(CodigoMotivo.LIMITE_DIARIO, "RN-010", "cortado"),
                        new Detalhes.LimiteDiario(bd("60.00"), false)),
                new ItemResultado(2, "d-011", "alimentacao", bd("120.00"), bd("120.00"), bd("90.00"),
                        Status.APROVADO_PARCIAL, motivo(CodigoMotivo.LIMITE_DIARIO, "RN-010", "cortado"),
                        new Detalhes.LimiteDiario(bd("90.00"), true)),
                new ItemResultado(3, "d-010", "hospedagem", bd("480.00"), bd("480.00"), bd("480.00"),
                        Status.APROVADO, motivo(CodigoMotivo.DENTRO_DO_LIMITE, "RN-011", "dentro"),
                        new Detalhes.LimiteHospedagem(bd("500.00"), java.math.BigInteger.valueOf(2))),
                aprovado(4, "d-012", "47.20", "47.20", "47.20"));
        JsonNode itens = lerSaida(texto).get("itens");

        JsonNode alimentacao = itens.get(0).get("detalhes");
        assertEquals("60.00", alimentacao.get("limite_aplicado").decimalValue().toPlainString());
        assertFalse(alimentacao.get("dia_de_viagem").booleanValue());
        assertEquals(2, alimentacao.size());

        JsonNode emViagem = itens.get(1).get("detalhes");
        assertEquals("90.00", emViagem.get("limite_aplicado").decimalValue().toPlainString());
        assertTrue(emViagem.get("dia_de_viagem").booleanValue());

        JsonNode hospedagem = itens.get(2).get("detalhes");
        assertEquals("500.00", hospedagem.get("limite_aplicado").decimalValue().toPlainString());
        assertEquals(2, hospedagem.get("diarias_consideradas").intValue());
        assertTrue(hospedagem.get("diarias_consideradas").isInt());
        assertEquals(2, hospedagem.size());

        // Sem detalhes, o campo é omitido (como no exemplo da spec).
        assertFalse(itens.get(3).has("detalhes"));
    }

    // ---- Outros casos da seção 4 ----

    @Test
    void saida_reproduz_o_exemplo_da_spec() {
        ItemResultado d001 = new ItemResultado(1, "d-001", "alimentacao", bd("72.50"), bd("72.50"), bd("60.00"),
                Status.APROVADO_PARCIAL,
                motivo(CodigoMotivo.LIMITE_DIARIO, "RN-010", "Excedente de 12,50 cortado ao limite diário de 60,00"),
                new Detalhes.LimiteDiario(bd("60.00"), false));
        ItemResultado d002 = new ItemResultado(2, "d-002", "alimentacao", bd("38.00"), bd("38.00"), bd("0.00"),
                Status.RECUSADO,
                motivo(CodigoMotivo.LIMITE_DIARIO_ESGOTADO, "RN-010", "Limite diário de alimentação já consumido"),
                new Detalhes.LimiteDiario(bd("60.00"), false));
        ItemResultado d012 = new ItemResultado(3, "d-012", "alimentacao", bd("47.20"), bd("47.20"), bd("47.20"),
                Status.APROVADO,
                motivo(CodigoMotivo.DENTRO_DO_LIMITE, "RN-010", "Valor dentro do limite diário de 60,00"),
                new Detalhes.LimiteDiario(bd("60.00"), false));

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

        String texto = SerializadorResultado.serializar(new ResultadoCalculo("c-0417", JULHO, bd("107.20"),
                new PoliticaAplicada("v4", "2026-07-01", null, PoliticaReembolso.Origem.PADRAO),
                Arrays.asList(d001, d002, d012)));

        assertEquals(lerSaida(esperado), lerSaida(texto), texto);
        // A ordem dos campos também segue a spec.
        assertTrue(texto.indexOf("\"colaborador_id\"") < texto.indexOf("\"competencia\""));
        assertTrue(texto.indexOf("\"competencia\"") < texto.indexOf("\"total_reembolsavel\""));
        assertTrue(texto.indexOf("\"total_reembolsavel\"") < texto.indexOf("\"politica_aplicada\""));
        assertTrue(texto.indexOf("\"politica_aplicada\"") < texto.indexOf("\"itens\""));
        assertTrue(texto.indexOf("\"valor_lancado\"") < texto.indexOf("\"moeda\""));
        assertTrue(texto.indexOf("\"moeda\"") < texto.indexOf("\"taxa_aplicada\""));
        assertTrue(texto.indexOf("\"taxa_aplicada\"") < texto.indexOf("\"valor_considerado\""));
    }

    @Test
    void saida_lista_vazia_gera_total_zero_e_nenhum_item() {
        // RN-001 e RN-012: despesas vazia gera total 0,00, sem itens.
        String texto = SerializadorResultado.serializar(
                new ResultadoCalculo("c-0417", JULHO, bd("0.00"), List.of()));
        JsonNode saida = lerSaida(texto);

        assertEquals("0.00", saida.get("total_reembolsavel").decimalValue().toPlainString());
        assertTrue(saida.get("itens").isArray());
        assertEquals(0, saida.get("itens").size());
        assertEquals("2026-07", saida.get("competencia").textValue());
    }

    @Test
    void saida_nao_escapa_acentos() {
        String texto = serializar("0.00",
                new ItemResultado(1, "d-1", "alimentacao", bd("10"), bd("10.00"), bd("10.00"), Status.APROVADO,
                        motivo(CodigoMotivo.DENTRO_DO_LIMITE, "RN-010", "Valor dentro do limite diário"), null));
        assertTrue(texto.contains("limite diário"), texto);
        assertFalse(texto.contains("\\u00"), texto);
    }

    @Test
    void saida_status_tem_os_quatro_valores_da_spec() {
        assertEquals(List.of("aprovado", "aprovado_parcial", "recusado", "ignorado"),
                Arrays.stream(Status.values()).map(Status::codigo).toList());
    }

    @Test
    void saida_codigos_de_motivo_sao_os_da_spec() {
        assertEquals(
                List.of("DENTRO_DO_LIMITE", "DADO_INVALIDO", "ESTORNO_IGNORADO", "CATEGORIA_FORA_DA_POLITICA",
                        "FORA_DO_PERIODO", "SEM_NOTA_FISCAL", "DUPLICATA", "LIMITE_DIARIO",
                        "LIMITE_DIARIO_ESGOTADO", "LIMITE_HOSPEDAGEM", "TAXA_DE_CAMBIO_AUSENTE"),
                Arrays.stream(CodigoMotivo.values()).map(Enum::name).toList());
    }

    @Test
    void saida_valor_com_mais_de_duas_casas_em_campo_de_duas_casas_e_erro() {
        // O arredondamento é da RN-002, feito antes. O serializador não arredonda em silêncio.
        ItemResultado errado = new ItemResultado(1, "d-1", "alimentacao", bd("33.333"), bd("33.333"), bd("33.33"),
                Status.APROVADO, motivo(CodigoMotivo.DENTRO_DO_LIMITE, "RN-010", "x"), null);
        assertThrows(ArithmeticException.class, () -> serializar("33.33", errado));
    }

    @Test
    void saida_item_valido_nao_vira_dado_invalido() {
        Item valido = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"categoria\": \"x\", \"valor\": 1}]")).get(0);
        assertThrows(IllegalArgumentException.class, () -> ItemResultado.deItemInvalido(valido));
    }
}
