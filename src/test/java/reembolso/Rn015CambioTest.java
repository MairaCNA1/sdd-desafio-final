package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Leitura, validação e consulta do arquivo de câmbio (T-027, RN-015). As taxas esperadas vêm do
 * próprio {@code cambio.json} do envelope e da spec 2.0 (RN-015 e seção 9, tabela 9.3).
 */
class Rn015CambioTest {

    private static final String BASE = """
            {"moeda_base": "BRL", "fonte": "x", "taxas": {
              "2026-07-17": {"USD": 5.47, "EUR": 5.96},
              "2026-07-20": {"USD": 5.50}}}""";

    static Cambio cambioDoEnvelope() throws IOException {
        String texto = Files.readString(Path.of("exemplos", "envelope", "cambio.json"), StandardCharsets.UTF_8);
        return LeitorCambio.ler(texto);
    }

    private static LocalDate dia(int dia) {
        return LocalDate.of(2026, 7, dia);
    }

    private static void aborta(String json, String trecho) {
        ErroEstrutural e = assertThrows(ErroEstrutural.class, () -> LeitorCambio.ler(json), json);
        assertTrue(e.getMessage().contains(trecho), e.getMessage());
    }

    @Test
    void rn015_taxa_do_dia_quando_ha_cotacao() throws IOException {
        Cambio c = cambioDoEnvelope();

        assertEquals(Optional.of(new BigDecimal("5.93")), c.taxa("EUR", dia(14)));
        assertEquals(Optional.of(new BigDecimal("5.88")), c.taxa("EUR", dia(15)));
        assertEquals(Optional.of(new BigDecimal("5.50")), c.taxa("USD", dia(20)));
        assertEquals(Optional.of(new BigDecimal("5.45")), c.taxa("USD", dia(22)));
    }

    @Test
    void rn015_sabado_usa_a_cotacao_anterior_de_sexta() throws IOException {
        // e-004: 18/07/2026 é sábado e não há cotação. Vale a de sexta, 17/07 (EUR 5,96).
        Cambio c = cambioDoEnvelope();

        assertEquals(Optional.of(new BigDecimal("5.96")), c.taxa("EUR", dia(18)));
        assertEquals(Optional.of(new BigDecimal("5.96")), c.taxa("EUR", dia(19)), "domingo também");
        assertEquals(Optional.of(new BigDecimal("5.47")), c.taxa("USD", dia(18)));
        assertEquals(Optional.of(new BigDecimal("6.01")), c.taxa("EUR", dia(20)), "segunda tem a própria cotação");
    }

    @Test
    void rn015_anterior_de_qualquer_idade_e_ignora_datas_sem_a_moeda() {
        // EUR só tem cotação em 17/07. USD tem em 17 e 20. Em 31/07, EUR volta 14 dias até a de 17/07.
        Cambio c = LeitorCambio.ler(BASE);

        assertEquals(Optional.of(new BigDecimal("5.96")), c.taxa("EUR", dia(31)));
        assertEquals(Optional.of(new BigDecimal("5.50")), c.taxa("USD", dia(31)));
        assertEquals(Optional.of(new BigDecimal("5.96")), c.taxa("EUR", dia(20)), "20/07 não traz EUR: vale a de 17/07");
    }

    @Test
    void rn015_sem_cotacao_anterior_nao_ha_taxa() throws IOException {
        // O arquivo começa em 13/07: antes disso não há taxa, e o sistema não estima uma.
        Cambio c = cambioDoEnvelope();

        assertEquals(Optional.empty(), c.taxa("EUR", dia(12)));
        assertEquals(Optional.empty(), c.taxa("USD", LocalDate.of(2026, 6, 30)));
    }

    @Test
    void rn015_moeda_que_nao_consta_nao_ha_taxa() throws IOException {
        // e-006: não há GBP no arquivo.
        assertEquals(Optional.empty(), cambioDoEnvelope().taxa("GBP", dia(21)));
    }

    @Test
    void rn015_brl_vale_1_sem_consultar_a_tabela() throws IOException {
        // Nem o câmbio vazio nem o do envelope (que não tem BRL) importam: BRL vale 1,00.
        assertEquals(Optional.of(new BigDecimal("1.00")), Cambio.vazio().taxa("BRL", dia(14)));
        assertEquals(Optional.of(new BigDecimal("1.00")), cambioDoEnvelope().taxa("BRL", dia(14)));
        assertEquals(Optional.of(new BigDecimal("1.00")), cambioDoEnvelope().taxa("BRL", LocalDate.of(2020, 1, 1)),
                "BRL não depende de data");
    }

    @Test
    void rn015_brl_no_arquivo_nao_muda_a_taxa_de_brl() {
        Cambio c = LeitorCambio.ler("{\"taxas\": {\"2026-07-17\": {\"BRL\": 2.00, \"EUR\": 5.96}}}");

        assertEquals(Optional.of(new BigDecimal("1.00")), c.taxa("BRL", dia(17)));
    }

    @Test
    void rn015_sem_arquivo_de_cambio_so_brl_tem_taxa() {
        assertEquals(Optional.empty(), Cambio.vazio().taxa("EUR", dia(14)));
        assertEquals(Optional.empty(), Cambio.vazio().taxa("USD", dia(14)));
    }

    @Test
    void rn015_le_o_cambio_do_envelope_com_as_taxas_como_estao_no_arquivo() throws IOException {
        Cambio c = cambioDoEnvelope();

        assertEquals("5.90", c.taxa("EUR", dia(16)).orElseThrow().toPlainString(), "zeros finais preservados");
        assertEquals("5.51", c.taxa("USD", dia(28)).orElseThrow().toPlainString());
    }

    @Test
    void rn015_moeda_do_arquivo_ignora_maiusculas_e_espacos() {
        Cambio c = LeitorCambio.ler("{\"taxas\": {\"2026-07-17\": {\"eur\": 5.96, \" usd \": 5.47}}}");

        assertEquals(Optional.of(new BigDecimal("5.96")), c.taxa("EUR", dia(17)));
        assertEquals(Optional.of(new BigDecimal("5.47")), c.taxa("USD", dia(17)));
    }

    @Test
    void rn015_taxas_vazio_e_valido_e_nao_tem_taxa_alguma() {
        Cambio c = LeitorCambio.ler("{\"taxas\": {}}");

        assertEquals(Optional.empty(), c.taxa("EUR", dia(17)));
        assertEquals(Optional.of(new BigDecimal("1.00")), c.taxa("BRL", dia(17)));
    }

    @Test
    void rn015_campos_informativos_sao_opcionais() {
        LeitorCambio.ler("{\"taxas\": {\"2026-07-17\": {\"EUR\": 5.96}}}");
    }

    @Test
    void rn015_cambio_malformado_aborta() {
        assertThrows(ErroEstrutural.class, () -> LeitorCambio.ler("{\"taxas\": "));
        assertThrows(ErroEstrutural.class, () -> LeitorCambio.ler(""));
        aborta("[]", "objeto");
        aborta("7", "objeto");
    }

    @Test
    void rn015_taxas_ausente_aborta() {
        aborta("{\"moeda_base\": \"BRL\"}", "taxas");
        aborta("{\"taxas\": []}", "taxas");
        aborta("{\"taxas\": null}", "taxas");
        aborta("{\"taxas\": 3}", "taxas");
    }

    @Test
    void rn015_data_invalida_aborta() {
        aborta(BASE.replace("2026-07-17", "2026-02-30"), "2026-02-30");
        aborta(BASE.replace("2026-07-17", "17/07/2026"), "17/07/2026");
        aborta(BASE.replace("2026-07-17", "2026-7-17"), "2026-7-17");
        aborta(BASE.replace("2026-07-17", ""), "AAAA-MM-DD");
    }

    @Test
    void rn015_cotacao_de_uma_data_que_nao_e_objeto_aborta() {
        aborta("{\"taxas\": {\"2026-07-17\": 5.96}}", "2026-07-17");
    }

    @Test
    void rn015_taxa_zero_ou_negativa_aborta() {
        aborta(BASE.replace("5.96", "0"), "maior que 0");
        aborta(BASE.replace("5.96", "0.00"), "maior que 0");
        aborta(BASE.replace("5.96", "-5.96"), "maior que 0");
    }

    @Test
    void rn015_taxa_nao_numerica_aborta() {
        aborta(BASE.replace("5.96", "\"5.96\""), "maior que 0");
        aborta(BASE.replace("5.96", "null"), "maior que 0");
        aborta(BASE.replace("5.96", "true"), "maior que 0");
    }

    @Test
    void rn015_codigo_de_moeda_sem_tres_letras_aborta() {
        aborta(BASE.replace("\"EUR\"", "\"EURO\""), "três letras");
        aborta(BASE.replace("\"EUR\"", "\"E1R\""), "três letras");
        aborta(BASE.replace("\"EUR\"", "\"\""), "três letras");
    }

    @Test
    void rn015_moeda_repetida_apos_normalizar_aborta() {
        // AMB-031: usd e USD na mesma data são duas taxas para a mesma moeda.
        aborta("{\"taxas\": {\"2026-07-17\": {\"usd\": 5.47, \"USD\": 5.50}}}", "repetido");
        aborta("{\"taxas\": {\"2026-07-17\": {\"EUR\": 5.96, \" eur \": 5.97}}}", "repetido");
        aborta("{\"taxas\": {\"2026-07-17\": {\"BRL\": 1, \"brl\": 1}}}", "repetido");
    }

    @Test
    void rn015_a_mesma_moeda_em_datas_diferentes_nao_e_repetida() {
        LeitorCambio.ler("{\"taxas\": {\"2026-07-17\": {\"USD\": 5.47}, \"2026-07-20\": {\"usd\": 5.50}}}");
    }

    @Test
    void rn015_cambio_moeda_base_diferente_de_brl_aborta() {
        aborta(BASE.replace("\"BRL\"", "\"USD\""), "moeda_base");
        aborta(BASE.replace("\"BRL\"", "1"), "moeda_base");
    }

    @Test
    void rn015_moeda_base_ausente_ou_nula_e_valida() {
        LeitorCambio.ler("{\"taxas\": {}}");
        LeitorCambio.ler("{\"moeda_base\": null, \"taxas\": {}}");
    }
}
