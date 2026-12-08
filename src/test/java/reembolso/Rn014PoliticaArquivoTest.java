package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import reembolso.PoliticaReembolso.Periodicidade;

/**
 * Leitura e validação do arquivo de política (T-022, RN-014). Os valores esperados
 * do arquivo real vêm do próprio {@code politica-v4.json} e da seção 4 da spec 2.0.
 */
class Rn014PoliticaArquivoTest {

    private static final String BASE = """
            {"versao": "v4", "vigencia": "2026-07-01", "moeda_base": "BRL",
             "padrao": {"alimentacao": {"limite": 60.00, "periodicidade": "dia"}},
             "centros_custo": {"CC-A": {"alimentacao": {"limite": 75.00, "periodicidade": "dia"}}},
             "nota_fiscal_obrigatoria_acima_de": 100.00, "acrescimo_em_viagem_percentual": 50}
            """.replace("\n", "");

    private static void aborta(String json, String trecho) {
        ErroEstrutural e = assertThrows(ErroEstrutural.class, () -> LeitorPolitica.ler(json), json);
        assertTrue(e.getMessage().contains(trecho), e.getMessage());
    }

    private static String sem(String campo, String valorNovo) {
        return BASE.replace(campo, valorNovo);
    }

    @Test
    void rn014_le_politica_v4_do_envelope() throws IOException {
        String texto = Files.readString(Path.of("exemplos", "envelope", "politica-v4.json"), StandardCharsets.UTF_8);

        PoliticaReembolso p = LeitorPolitica.ler(texto);

        assertEquals("v4", p.versao());
        assertEquals("2026-07-01", p.vigencia());
        assertEquals(new BigDecimal("100.00"), p.notaFiscalObrigatoriaAcimaDe());
        assertEquals(0, new BigDecimal("50").compareTo(p.acrescimoEmViagemPercentual()));
        assertEquals(3, p.padrao().size());
        assertEquals(new BigDecimal("60.00"), p.padrao().get("alimentacao").limite());
        assertEquals(new BigDecimal("80.00"), p.padrao().get("transporte_urbano").limite());
        assertEquals(new PoliticaReembolso.Regra(new BigDecimal("250.00"), Periodicidade.DIARIA),
                p.padrao().get("hospedagem"));
        assertEquals(3, p.centrosCusto().size());
        var eng = p.centrosCusto().get("cc-eng-plataforma");
        assertEquals(new BigDecimal("75.00"), eng.get("alimentacao").limite());
        assertEquals(0, eng.get("hospedagem").limite().signum(), "limite 0,00 é lido, não rejeitado");
        var comercial = p.centrosCusto().get("cc-comercial");
        assertEquals(new BigDecimal("300.00"), comercial.get("representacao").limite());
        assertEquals(Periodicidade.DIA, comercial.get("representacao").periodicidade());
        assertEquals(new BigDecimal("400.00"), comercial.get("hospedagem").limite());
        var adm = p.centrosCusto().get("cc-adm");
        assertEquals(2, adm.size());
        assertNull(adm.get("hospedagem"), "CC-ADM não lista hospedagem");
    }

    @Test
    void rn014_versao_e_vigencia_sao_opcionais() {
        PoliticaReembolso p = LeitorPolitica.ler(sem("\"versao\": \"v4\", \"vigencia\": \"2026-07-01\", ", ""));

        assertNull(p.versao());
        assertNull(p.vigencia());
    }

    @Test
    void rn014_centros_custo_vazio_e_valido() {
        PoliticaReembolso p = LeitorPolitica.ler(sem("{\"CC-A\": {\"alimentacao\": {\"limite\": 75.00,"
                + " \"periodicidade\": \"dia\"}}}", "{}"));

        assertTrue(p.centrosCusto().isEmpty());
    }

    @Test
    void rn014_politica_sem_padrao_aborta() {
        aborta(sem("\"padrao\"", "\"outro\""), "padrao");
        aborta(sem("\"padrao\": {\"alimentacao\": {\"limite\": 60.00, \"periodicidade\": \"dia\"}}",
                "\"padrao\": 7"), "padrao");
    }

    @Test
    void rn014_centros_custo_ausente_ou_nao_objeto_aborta() {
        aborta(sem("\"centros_custo\"", "\"centros\""), "centros_custo");
        aborta(sem("{\"CC-A\": {\"alimentacao\": {\"limite\": 75.00, \"periodicidade\": \"dia\"}}}", "[]"),
                "centros_custo");
    }

    @Test
    void rn014_limite_negativo_aborta() {
        aborta(sem("\"limite\": 60.00", "\"limite\": -0.01"), "limite");
    }

    @Test
    void rn014_limite_ausente_ou_nao_numerico_aborta() {
        aborta(sem("\"limite\": 60.00, ", ""), "limite");
        aborta(sem("\"limite\": 60.00", "\"limite\": \"60\""), "limite");
        aborta(sem("\"limite\": 75.00", "\"limite\": null"), "limite");
    }

    @Test
    void rn014_periodicidade_desconhecida_aborta() {
        aborta(sem("\"periodicidade\": \"dia\"}}, \"centros", "\"periodicidade\": \"mes\"}}, \"centros"),
                "periodicidade");
        aborta(sem(", \"periodicidade\": \"dia\"}}, \"centros", "}}, \"centros"), "periodicidade");
        aborta(sem("\"periodicidade\": \"dia\"}}, \"centros", "\"periodicidade\": \"Dia\"}}, \"centros"),
                "periodicidade");
    }

    @Test
    void rn014_nota_fiscal_ausente_ou_negativa_aborta() {
        aborta(sem("\"nota_fiscal_obrigatoria_acima_de\": 100.00, ", ""), "nota_fiscal_obrigatoria_acima_de");
        aborta(sem("100.00", "-1"), "nota_fiscal_obrigatoria_acima_de");
        aborta(sem("100.00", "\"100\""), "nota_fiscal_obrigatoria_acima_de");
    }

    @Test
    void rn014_nota_fiscal_zero_e_valida() {
        assertEquals(0, LeitorPolitica.ler(sem("100.00", "0")).notaFiscalObrigatoriaAcimaDe().signum());
    }

    @Test
    void rn014_acrescimo_nao_numerico_aborta() {
        aborta(sem("\"acrescimo_em_viagem_percentual\": 50", "\"acrescimo_em_viagem_percentual\": \"50\""),
                "acrescimo_em_viagem_percentual");
        aborta(sem(", \"acrescimo_em_viagem_percentual\": 50", ""), "acrescimo_em_viagem_percentual");
        aborta(sem("percentual\": 50", "percentual\": -5"), "acrescimo_em_viagem_percentual");
    }

    @Test
    void rn014_moeda_base_diferente_de_brl_aborta() {
        aborta(sem("\"BRL\"", "\"USD\""), "moeda_base");
        aborta(sem("\"BRL\"", "1"), "moeda_base");
    }

    @Test
    void rn014_moeda_base_ausente_e_valida() {
        LeitorPolitica.ler(sem(", \"moeda_base\": \"BRL\"", ""));
    }

    @Test
    void rn014_centros_duplicados_apos_normalizar_abortam() {
        String duplicado = sem("\"CC-A\": {\"alimentacao\": {\"limite\": 75.00, \"periodicidade\": \"dia\"}}",
                "\"CC-A\": {}, \" cc-a \": {}");

        aborta(duplicado, "centro de custo repetido");
    }

    @Test
    void rn014_categorias_duplicadas_apos_normalizar_abortam() {
        String duplicado = sem("\"alimentacao\": {\"limite\": 60.00, \"periodicidade\": \"dia\"}",
                "\"alimentacao\": {\"limite\": 60.00, \"periodicidade\": \"dia\"},"
                        + " \"Alimentacao\": {\"limite\": 1, \"periodicidade\": \"dia\"}");

        aborta(duplicado, "categoria repetida");
    }

    @Test
    void rn014_tabela_ou_categoria_que_nao_e_objeto_aborta() {
        aborta(sem("\"CC-A\": {\"alimentacao\": {\"limite\": 75.00, \"periodicidade\": \"dia\"}}", "\"CC-A\": 3"),
                "CC-A");
        aborta(sem("\"alimentacao\": {\"limite\": 60.00, \"periodicidade\": \"dia\"}", "\"alimentacao\": 60"),
                "alimentacao");
    }

    @Test
    void rn014_raiz_que_nao_e_objeto_aborta() {
        aborta("[]", "objeto");
        aborta("7", "objeto");
    }

    @Test
    void rn014_json_malformado_aborta() {
        assertThrows(ErroEstrutural.class, () -> LeitorPolitica.ler("{\"padrao\": "));
        assertThrows(ErroEstrutural.class, () -> LeitorPolitica.ler(""));
    }
}
