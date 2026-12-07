package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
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
}
