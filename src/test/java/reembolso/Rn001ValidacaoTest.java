package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * RN-001, erros estruturais (T-003), e AMB-015 e AMB-007. Os resultados
 * esperados vêm da spec: seção 4 (campos) e RN-001 (o que aborta e o que é
 * válido). Os erros de item ficam para a T-004.
 */
class Rn001ValidacaoTest {

    private static final String DESPESAS_VAZIAS = "\"despesas\": []";

    private static String periodoJulho() {
        return "\"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}";
    }

    private static Periodo validar(String json) {
        return ValidadorEntrada.validarEstrutura(LeitorJson.ler(json));
    }

    /** Afirma que a entrada aborta, e que a mensagem cita o problema encontrado. */
    private static void assertAborta(String json, String trechoDaMensagem) {
        ErroEstrutural erro = assertThrows(ErroEstrutural.class, () -> validar(json));
        assertTrue(erro.getMessage().contains(trechoDaMensagem),
                "a mensagem deveria citar '" + trechoDaMensagem + "', mas foi: " + erro.getMessage());
    }

    // ---- Os testes previstos na T-003 ----

    @Test
    void rn001_arquivo_malformado_aborta() {
        ErroEstrutural erro = assertThrows(ErroEstrutural.class, () -> LeitorJson.ler("{ \"periodo\": "));
        assertTrue(erro.getMessage().contains("malformado"), erro.getMessage());
    }

    @Test
    void rn001_periodo_ausente_aborta() {
        assertAborta("{ " + DESPESAS_VAZIAS + " }", "periodo");
    }

    @Test
    void rn001_competencia_fora_do_formato_aborta() {
        // AAAA-MM: o mês tem dois dígitos. "2026-7", "202607" e "julho/2026" estão fora do formato.
        for (String competencia : new String[] {"2026-7", "202607", "julho/2026", "2026-07-01", ""}) {
            String json = "{ \"periodo\": {\"competencia\": \"" + competencia
                    + "\", \"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}, " + DESPESAS_VAZIAS + " }";
            assertAborta(json, "competencia");
        }
    }

    @Test
    void rn001_inicio_posterior_a_fim_aborta() {
        String json = "{ \"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-31\","
                + " \"fim\": \"2026-07-01\"}, " + DESPESAS_VAZIAS + " }";
        assertAborta(json, "posterior");
    }

    @Test
    void rn001_competencia_2026_08_com_periodo_de_julho_aborta() {
        // Exemplo da spec: competência "2026-08" com período de julho aborta.
        String json = "{ \"periodo\": {\"competencia\": \"2026-08\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, " + DESPESAS_VAZIAS + " }";
        assertAborta(json, "competência");
    }

    @Test
    void rn001_despesas_ausente_aborta() {
        assertAborta("{ " + periodoJulho() + " }", "despesas");
    }

    @Test
    void rn001_despesas_vazia_e_valida() {
        // RN-001: uma lista vazia é válida (gera total 0,00 e nenhum item, nas tasks seguintes).
        Periodo periodo = validar("{ " + periodoJulho() + ", " + DESPESAS_VAZIAS + " }");
        assertEquals(new Periodo(YearMonth.of(2026, 7), LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31)),
                periodo);
    }

    // ---- Outros casos da RN-001 (erros estruturais) e da seção 4 ----

    @Test
    void rn001_mes_de_fim_diferente_da_competencia_aborta() {
        // RN-001: o mês de inicio ou o de fim diferente de competencia.
        String json = "{ \"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-08-01\"}, " + DESPESAS_VAZIAS + " }";
        assertAborta(json, "'fim'");
    }

    @Test
    void rn001_inicio_igual_a_fim_e_valido() {
        // Os extremos são inclusivos (seção 4), então um período de um só dia vale.
        Periodo periodo = validar("{ \"periodo\": {\"competencia\": \"2026-07\", \"inicio\": \"2026-07-15\","
                + " \"fim\": \"2026-07-15\"}, " + DESPESAS_VAZIAS + " }");
        assertEquals(LocalDate.of(2026, 7, 15), periodo.inicio());
        assertEquals(LocalDate.of(2026, 7, 15), periodo.fim());
    }

    @Test
    void rn001_periodo_nulo_ou_de_tipo_errado_aborta() {
        // Tipos, nulos e vazios (RN-001): periodo nulo ou de tipo errado é erro estrutural.
        assertAborta("{ \"periodo\": null, " + DESPESAS_VAZIAS + " }", "periodo");
        assertAborta("{ \"periodo\": \"2026-07\", " + DESPESAS_VAZIAS + " }", "periodo");
        assertAborta("{ \"periodo\": [], " + DESPESAS_VAZIAS + " }", "periodo");
    }

    @Test
    void rn001_competencia_ausente_nula_ou_de_tipo_errado_aborta() {
        String semCompetencia = "{ \"periodo\": {\"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}, "
                + DESPESAS_VAZIAS + " }";
        assertAborta(semCompetencia, "competencia");
        String nula = "{ \"periodo\": {\"competencia\": null, \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, " + DESPESAS_VAZIAS + " }";
        assertAborta(nula, "competencia");
        String numero = "{ \"periodo\": {\"competencia\": 202607, \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, " + DESPESAS_VAZIAS + " }";
        assertAborta(numero, "competencia");
    }

    @Test
    void rn001_competencia_com_mes_13_aborta() {
        // "2026-13" tem o formato de dígitos de AAAA-MM, mas não é um mês.
        String json = "{ \"periodo\": {\"competencia\": \"2026-13\", \"inicio\": \"2026-07-01\","
                + " \"fim\": \"2026-07-31\"}, " + DESPESAS_VAZIAS + " }";
        assertAborta(json, "competencia");
    }

    @Test
    void rn001_inicio_ou_fim_ausente_nulo_vazio_ou_invalido_aborta() {
        String modelo = "{ \"periodo\": {\"competencia\": \"2026-07\", %s}, " + DESPESAS_VAZIAS + " }";
        // inicio ausente
        assertAborta(String.format(modelo, "\"fim\": \"2026-07-31\""), "inicio");
        // fim ausente
        assertAborta(String.format(modelo, "\"inicio\": \"2026-07-01\""), "fim");
        // nulo
        assertAborta(String.format(modelo, "\"inicio\": null, \"fim\": \"2026-07-31\""), "inicio");
        // vazio, e só com espaços
        assertAborta(String.format(modelo, "\"inicio\": \"\", \"fim\": \"2026-07-31\""), "inicio");
        assertAborta(String.format(modelo, "\"inicio\": \"2026-07-01\", \"fim\": \"   \""), "fim");
        // de tipo errado
        assertAborta(String.format(modelo, "\"inicio\": 20260701, \"fim\": \"2026-07-31\""), "inicio");
        // data inexistente no calendário
        assertAborta(String.format(modelo, "\"inicio\": \"2026-07-01\", \"fim\": \"2026-07-32\""), "fim");
        // fora do formato AAAA-MM-DD
        assertAborta(String.format(modelo, "\"inicio\": \"01/07/2026\", \"fim\": \"2026-07-31\""), "inicio");
    }

    @Test
    void rn001_despesas_nula_ou_que_nao_e_lista_aborta() {
        assertAborta("{ " + periodoJulho() + ", \"despesas\": null }", "despesas");
        assertAborta("{ " + periodoJulho() + ", \"despesas\": {} }", "despesas");
        assertAborta("{ " + periodoJulho() + ", \"despesas\": \"d-001\" }", "despesas");
    }

    @Test
    void rn001_arquivo_que_nao_e_um_objeto_aborta() {
        // Um JSON bem formado que não é um objeto não tem periodo nem despesas.
        assertAborta("[]", "objeto");
        assertAborta("123", "objeto");
        assertAborta("null", "objeto");
    }

    @Test
    void rn001_arquivo_vazio_ou_com_lixo_depois_do_json_aborta() {
        assertThrows(ErroEstrutural.class, () -> LeitorJson.ler(""));
        assertThrows(ErroEstrutural.class, () -> LeitorJson.ler("   \n  "));
        assertThrows(ErroEstrutural.class,
                () -> LeitorJson.ler("{ " + periodoJulho() + ", " + DESPESAS_VAZIAS + " } lixo"));
    }

    @Test
    void rn001_colaborador_ausente_nao_e_erro_estrutural() {
        // Seção 4: colaborador não é obrigatório. A entrada sem ele continua válida.
        Periodo periodo = validar("{ " + periodoJulho() + ", " + DESPESAS_VAZIAS + " }");
        assertEquals(YearMonth.of(2026, 7), periodo.competencia());
    }

    @Test
    void rn001_exemplo_oficial_tem_estrutura_valida() throws Exception {
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        Periodo periodo = validar(texto);
        assertEquals(new Periodo(YearMonth.of(2026, 7), LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31)),
                periodo);
    }

    // =====================================================================
    // T-004: erros de item (DADO_INVALIDO), tipos, nulos e vazios
    // Um item inválido sai marcado e não derruba os demais (RN-001, AMB-015).
    // =====================================================================

    /** Um item completo e válido, com os campos obrigatórios. */
    private static final String ITEM_VALIDO =
            "{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"categoria\": \"alimentacao\", \"valor\": 10.00}";

    /** Monta uma despesa a partir dos campos, no formato JSON, separados por vírgula. */
    private static String item(String... campos) {
        return "{" + String.join(", ", campos) + "}";
    }

    private static List<Item> itens(String... despesas) {
        return ValidadorEntrada.validarItens(LeitorJson.ler("[" + String.join(", ", despesas) + "]"));
    }

    private static final String ID = "\"id\": \"d-1\"";
    private static final String DATA = "\"data\": \"2026-07-03\"";
    private static final String CATEGORIA = "\"categoria\": \"alimentacao\"";
    private static final String VALOR = "\"valor\": 10.00";

    /** Afirma que o único item é inválido e que a mensagem cita o campo que falhou. */
    private static Item assertInvalido(String despesa, String trechoDaMensagem) {
        Item resultado = itens(despesa).get(0);
        assertFalse(resultado.valido(), "o item deveria ser DADO_INVALIDO: " + despesa);
        assertTrue(resultado.motivoInvalido().contains(trechoDaMensagem),
                "a mensagem deveria citar '" + trechoDaMensagem + "', mas foi: " + resultado.motivoInvalido());
        return resultado;
    }

    @Test
    void rn001_item_sem_id_e_dado_invalido_e_demais_seguem() {
        List<Item> resultado = itens(
                ITEM_VALIDO,
                item(DATA, CATEGORIA, VALOR),
                "{\"id\": \"d-3\", \"data\": \"2026-07-04\", \"categoria\": \"transporte_urbano\", \"valor\": 20.00}");

        assertEquals(3, resultado.size());
        assertTrue(resultado.get(0).valido());
        assertFalse(resultado.get(1).valido());
        assertNull(resultado.get(1).id());
        assertTrue(resultado.get(2).valido());
        assertEquals("d-3", resultado.get(2).id());
    }

    @Test
    void rn001_item_sem_valor_e_dado_invalido() {
        Item resultado = assertInvalido(item(ID, DATA, CATEGORIA), "Campo obrigatório ausente: valor");
        assertNull(resultado.valorLancado());
        assertNull(resultado.valorConsiderado());
    }

    @Test
    void rn001_item_sem_data_ou_categoria_e_dado_invalido() {
        assertInvalido(item(ID, CATEGORIA, VALOR), "Campo obrigatório ausente: data");
        Item semCategoria = assertInvalido(item(ID, DATA, VALOR), "Campo obrigatório ausente: categoria");
        assertNull(semCategoria.categoria());
    }

    @Test
    void rn001_valor_abc_deixa_valores_nulos() {
        // Spec: um item com valor "abc" sai com valor_lancado e valor_considerado nulos.
        Item resultado = assertInvalido(item(ID, DATA, CATEGORIA, "\"valor\": \"abc\""), "valor");
        assertNull(resultado.valorLancado());
        assertNull(resultado.valorConsiderado());
        // Os campos válidos continuam preenchidos.
        assertEquals("d-1", resultado.id());
        assertEquals("alimentacao", resultado.categoria());
    }

    @Test
    void rn001_valor_booleano_e_dado_invalido() {
        // Para valor, texto e verdadeiro/falso não são números.
        assertInvalido(item(ID, DATA, CATEGORIA, "\"valor\": true"), "valor");
        assertInvalido(item(ID, DATA, CATEGORIA, "\"valor\": false"), "valor");
        // Um número escrito como texto também não é número.
        assertInvalido(item(ID, DATA, CATEGORIA, "\"valor\": \"10.50\""), "valor");
    }

    @Test
    void rn001_valor_null_e_dado_invalido() {
        Item resultado = assertInvalido(item(ID, DATA, CATEGORIA, "\"valor\": null"), "valor");
        assertNull(resultado.valorLancado());
        assertNull(resultado.valorConsiderado());
    }

    @Test
    void rn001_data_inexistente_e_dado_invalido() {
        // A data precisa ser uma data de calendário existente, no formato AAAA-MM-DD.
        assertInvalido(item(ID, "\"data\": \"2026-02-30\"", CATEGORIA, VALOR), "data");
        assertInvalido(item(ID, "\"data\": \"2026-13-01\"", CATEGORIA, VALOR), "data");
        assertInvalido(item(ID, "\"data\": \"03/07/2026\"", CATEGORIA, VALOR), "data");
        assertInvalido(item(ID, "\"data\": null", CATEGORIA, VALOR), "data");
        assertInvalido(item(ID, "\"data\": 20260703", CATEGORIA, VALOR), "data");
        // data vazia é inválida (spec: "data e valor vazios são inválidos").
        assertInvalido(item(ID, "\"data\": \"\"", CATEGORIA, VALOR), "data");
    }

    @Test
    void rn001_nota_fiscal_sim_e_dado_invalido() {
        // Spec: tem_nota_fiscal igual a "sim" é recusado com DADO_INVALIDO, e os demais seguem.
        List<Item> resultado = itens(
                item(ID, DATA, CATEGORIA, VALOR, "\"tem_nota_fiscal\": \"sim\""),
                ITEM_VALIDO);
        assertFalse(resultado.get(0).valido());
        assertTrue(resultado.get(0).motivoInvalido().contains("tem_nota_fiscal"));
        assertTrue(resultado.get(1).valido());
        // Número e texto "true" também não são verdadeiro/falso.
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"tem_nota_fiscal\": 1"), "tem_nota_fiscal");
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"tem_nota_fiscal\": \"true\""), "tem_nota_fiscal");
    }

    @Test
    void rn001_nota_fiscal_null_e_dado_invalido() {
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"tem_nota_fiscal\": null"), "tem_nota_fiscal");
    }

    @Test
    void rn001_fornecedor_numerico_e_dado_invalido() {
        // Spec: fornecedor igual a null ou a um número é DADO_INVALIDO só no item.
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"fornecedor\": 123"), "fornecedor");
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"fornecedor\": null"), "fornecedor");
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"fornecedor\": true"), "fornecedor");
    }

    @Test
    void rn001_descricao_null_e_dado_invalido() {
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"descricao\": null"), "descricao");
        assertInvalido(item(ID, DATA, CATEGORIA, VALOR, "\"descricao\": 5"), "descricao");
    }

    @Test
    void rn001_campos_opcionais_ausentes_sao_validos() {
        // Seção 4: descricao, fornecedor e tem_nota_fiscal são opcionais.
        Item resultado = itens(item(ID, DATA, CATEGORIA, VALOR)).get(0);
        assertTrue(resultado.valido());
        assertNull(resultado.motivoInvalido());
        assertEquals("", resultado.descricao());          // ausente = vazio
        assertNull(resultado.fornecedor());               // ausente: nunca é duplicata
        assertFalse(resultado.temNotaFiscal());           // ausente = falso
    }

    @Test
    void rn001_id_vazio_e_dado_invalido() {
        // Spec: um item com id vazio ("") é recusado com DADO_INVALIDO, e o id sai nulo.
        Item resultado = assertInvalido(item("\"id\": \"\"", DATA, CATEGORIA, VALOR), "id");
        assertNull(resultado.id());
        // Só com espaços também é vazio.
        assertNull(assertInvalido(item("\"id\": \"   \"", DATA, CATEGORIA, VALOR), "id").id());
        // id nulo ou de tipo errado também invalida.
        assertInvalido(item("\"id\": null", DATA, CATEGORIA, VALOR), "id");
        assertInvalido(item("\"id\": 7", DATA, CATEGORIA, VALOR), "id");
    }

    @Test
    void rn001_descricao_vazia_equivale_a_ausente() {
        Item vazia = itens(item(ID, DATA, CATEGORIA, VALOR, "\"descricao\": \"\"")).get(0);
        assertTrue(vazia.valido());
        assertEquals("", vazia.descricao());
        // Só com espaços é vazia também.
        Item espacos = itens(item(ID, DATA, CATEGORIA, VALOR, "\"descricao\": \"   \"")).get(0);
        assertTrue(espacos.valido());
        assertEquals("", espacos.descricao());
        // Uma descrição com texto é mantida.
        Item comTexto = itens(item(ID, DATA, CATEGORIA, VALOR, "\"descricao\": \"Hotel, 2 diarias\"")).get(0);
        assertEquals("Hotel, 2 diarias", comTexto.descricao());
    }

    @Test
    void rn001_fornecedor_vazio_equivale_a_ausente() {
        // Spec: fornecedor vazio equivale a fornecedor ausente (nunca é duplicata, RN-008).
        Item vazio = itens(item(ID, DATA, CATEGORIA, VALOR, "\"fornecedor\": \"\"")).get(0);
        assertTrue(vazio.valido());
        assertNull(vazio.fornecedor());
        Item espacos = itens(item(ID, DATA, CATEGORIA, VALOR, "\"fornecedor\": \"  \"")).get(0);
        assertTrue(espacos.valido());
        assertNull(espacos.fornecedor());
        Item comTexto = itens(item(ID, DATA, CATEGORIA, VALOR, "\"fornecedor\": \"Bistro Central\"")).get(0);
        assertEquals("Bistro Central", comTexto.fornecedor());
    }

    @Test
    void rn001_categoria_vazia_nao_e_dado_invalido() {
        // Spec: categoria vazia não é reconhecida (RN-005, tratada em outra task). Não é erro de item.
        Item resultado = itens(item(ID, DATA, "\"categoria\": \"\"", VALOR)).get(0);
        assertTrue(resultado.valido());
        assertEquals("", resultado.categoria());
    }

    @Test
    void rn001_categoria_nula_ou_de_tipo_errado_e_dado_invalido() {
        assertNull(assertInvalido(item(ID, DATA, "\"categoria\": null", VALOR), "categoria").categoria());
        assertNull(assertInvalido(item(ID, DATA, "\"categoria\": 3", VALOR), "categoria").categoria());
    }

    @Test
    void rn001_elemento_que_nao_e_objeto_e_dado_invalido() {
        // Spec: um elemento de despesas que é um número vira um item DADO_INVALIDO com campos nulos.
        List<Item> resultado = itens("42", "\"texto\"", "null", "[]", "true", ITEM_VALIDO);

        assertEquals(6, resultado.size());
        for (int i = 0; i < 5; i++) {
            Item invalido = resultado.get(i);
            assertFalse(invalido.valido(), "posição " + (i + 1));
            assertTrue(invalido.motivoInvalido().contains("objeto"), invalido.motivoInvalido());
            assertEquals(i + 1, invalido.posicao());
            assertNull(invalido.id());
            assertNull(invalido.categoria());
            assertNull(invalido.data());
            assertNull(invalido.fornecedor());
            assertNull(invalido.valorLancado());
            assertNull(invalido.valorConsiderado());
        }
        // O item válido que vem depois segue normalmente.
        assertTrue(resultado.get(5).valido());
        assertEquals(6, resultado.get(5).posicao());
    }

    @Test
    void rn001_dois_itens_sem_id_distinguem_por_posicao() {
        // Spec: dois itens sem id na mesma entrada continuam distinguíveis pela posição.
        List<Item> resultado = itens(item(DATA, CATEGORIA, VALOR), item(DATA, CATEGORIA, VALOR));

        assertNull(resultado.get(0).id());
        assertNull(resultado.get(1).id());
        assertEquals(1, resultado.get(0).posicao());
        assertEquals(2, resultado.get(1).posicao());
    }

    // ---- Itens válidos: o que é lido e guardado ----

    @Test
    void rn001_item_valido_guarda_os_campos_e_arredonda_o_valor() {
        Item resultado = itens(item("\"id\": \"d-011\"", "\"data\": \"2026-07-15\"",
                "\"categoria\": \"alimentacao\"", "\"descricao\": \"Cafe da manha hotel\"",
                "\"fornecedor\": \"Hotel Copa Sul\"", "\"valor\": 33.333", "\"tem_nota_fiscal\": true")).get(0);

        assertTrue(resultado.valido());
        assertEquals(1, resultado.posicao());
        assertEquals("d-011", resultado.id());
        assertEquals(LocalDate.of(2026, 7, 15), resultado.data());
        assertEquals("alimentacao", resultado.categoria());
        assertEquals("Cafe da manha hotel", resultado.descricao());
        assertEquals("Hotel Copa Sul", resultado.fornecedor());
        assertEquals(new BigDecimal("33.333"), resultado.valorLancado());
        assertEquals(new BigDecimal("33.33"), resultado.valorConsiderado()); // RN-002
        assertTrue(resultado.temNotaFiscal());
    }

    @Test
    void rn001_valor_negativo_e_zero_sao_validos() {
        // Seção 4: valor negativo é estorno. Seção 7: valor zero é despesa comum. Nenhum é erro de item.
        Item estorno = itens(item(ID, DATA, CATEGORIA, "\"valor\": -45.00")).get(0);
        assertTrue(estorno.valido());
        assertEquals(new BigDecimal("-45.00"), estorno.valorLancado());
        Item zero = itens(item(ID, DATA, CATEGORIA, "\"valor\": 0")).get(0);
        assertTrue(zero.valido());
        assertEquals(new BigDecimal("0.00"), zero.valorConsiderado());
    }

    @Test
    void rn001_lista_vazia_gera_nenhum_item() {
        assertEquals(List.of(), itens());
    }

    @Test
    void rn001_itens_mantem_a_ordem_e_a_posicao_da_entrada() {
        List<Item> resultado = itens(
                "{\"id\": \"a\", \"data\": \"2026-07-01\", \"categoria\": \"x\", \"valor\": 1}",
                "{\"id\": \"b\", \"data\": \"2026-07-02\", \"categoria\": \"x\", \"valor\": 2}",
                "{\"id\": \"c\", \"data\": \"2026-07-03\", \"categoria\": \"x\", \"valor\": 3}");
        assertEquals(List.of("a", "b", "c"), resultado.stream().map(Item::id).toList());
        assertEquals(List.of(1, 2, 3), resultado.stream().map(Item::posicao).toList());
    }

    @Test
    void rn001_exemplo_oficial_tem_14_itens_validos() throws Exception {
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        List<Item> resultado = ValidadorEntrada.validarItens(LeitorJson.ler(texto).get("despesas"));

        assertEquals(14, resultado.size());
        assertTrue(resultado.stream().allMatch(Item::valido));
        assertEquals("d-001", resultado.get(0).id());
        assertEquals("d-014", resultado.get(13).id());
        assertEquals(14, resultado.get(13).posicao());
        // d-009 é um estorno (-45,00) e d-011 vale 33,333: nenhum é erro de item.
        assertEquals(new BigDecimal("-45.00"), resultado.get(8).valorLancado());
        assertEquals(new BigDecimal("33.33"), resultado.get(10).valorConsiderado());
    }

    @Test
    void rn001_item_com_varios_erros_cita_o_primeiro_campo_da_ordem_da_spec() {
        // Sem id e sem valor: a mensagem cita o id (primeiro na ordem da seção 4), e os dois saem nulos.
        Item resultado = itens(item(DATA, CATEGORIA)).get(0);
        assertFalse(resultado.valido());
        assertTrue(resultado.motivoInvalido().contains("id"), resultado.motivoInvalido());
        assertNull(resultado.id());
        assertNull(resultado.valorLancado());
    }
}
