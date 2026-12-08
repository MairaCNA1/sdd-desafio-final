package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Validação e normalização do campo {@code moeda} do item (T-028, RN-001, RN-015 e AMB-023).
 * Os esperados vêm da spec 2.0 (RN-001, RN-015 e seção 7).
 */
class Rn015MoedaTest {

    private static String moeda(String json) {
        return "\"moeda\": " + json;
    }

    private static Item item(String... extras) {
        return EntradaDeTeste.itens(EntradaDeTeste.despesa("x", "2026-07-10", "alimentacao", "10.00", extras)).get(0);
    }

    @Test
    void rn015_moeda_ausente_vale_brl() {
        Item item = item();

        assertEquals("BRL", item.moeda());
        assertTrue(item.valido());
    }

    @Test
    void rn015_moeda_vazia_ou_so_espacos_vale_brl() {
        assertEquals("BRL", item(moeda("\"\"")).moeda());
        assertEquals("BRL", item(moeda("\"   \"")).moeda());
        assertTrue(item(moeda("\"\"")).valido());
    }

    @Test
    void rn015_moeda_minuscula_e_espacos_viram_maiusculas() {
        assertEquals("EUR", item(moeda("\"eur\"")).moeda());
        assertEquals("EUR", item(moeda("\" EUR \"")).moeda());
        assertEquals("USD", item(moeda("\"Usd\"")).moeda());
        assertEquals("BRL", item(moeda("\"brl\"")).moeda());
        assertTrue(item(moeda("\" eur \"")).valido());
    }

    @Test
    void rn015_codigo_de_tres_letras_nao_e_conferido_contra_a_lista_iso() {
        // "XYZ" não existe, mas o formato é de moeda: o item é válido e só falta a taxa (T-029).
        Item item = item(moeda("\"xyz\""));

        assertEquals("XYZ", item.moeda());
        assertTrue(item.valido());
    }

    @Test
    void rn001_moeda_numero_e_dado_invalido() {
        Item item = item(moeda("123"));

        assertTrue(!item.valido());
        assertNull(item.moeda());
        assertTrue(item.motivoInvalido().contains("moeda"), item.motivoInvalido());
    }

    @Test
    void rn001_moeda_nula_booleana_ou_objeto_e_dado_invalido() {
        for (String valor : List.of("null", "true", "{}", "[]", "1.5")) {
            Item item = item(moeda(valor));

            assertTrue(!item.valido(), valor);
            assertNull(item.moeda(), valor);
            assertTrue(item.motivoInvalido().contains("moeda"), valor + ": " + item.motivoInvalido());
        }
    }

    @Test
    void rn001_moeda_sem_tres_letras_e_dado_invalido() {
        for (String valor : List.of("\"EURO\"", "\"EU\"", "\"E1R\"", "\"E R\"", "\"€€€\"", "\"1\"", "\"EU R\"")) {
            Item item = item(moeda(valor));

            assertTrue(!item.valido(), valor);
            assertNull(item.moeda(), valor);
            assertTrue(item.motivoInvalido().contains("moeda"), valor + ": " + item.motivoInvalido());
        }
    }

    @Test
    void rn001_moeda_invalida_sai_como_dado_invalido_sem_derrubar_os_demais() {
        Contexto c = new Motor().avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(
                EntradaDeTeste.despesa("ruim", "2026-07-10", "alimentacao", "10.00", moeda("\"EURO\"")),
                EntradaDeTeste.despesa("boa", "2026-07-10", "alimentacao", "10.00", EntradaDeTeste.nota(true))));

        Decisao ruim = EntradaDeTeste.decisaoDe(c, "ruim");
        assertEquals(Status.RECUSADO, ruim.status());
        assertEquals(CodigoMotivo.DADO_INVALIDO, ruim.motivo().codigo());
        assertEquals("RN-001", ruim.motivo().regra());
        assertEquals(Status.APROVADO, EntradaDeTeste.decisaoDe(c, "boa").status());
    }

    @Test
    void rn015_moeda_invalida_sai_com_moeda_nula() {
        // O item mantém o valor lançado, que era válido, e o campo moeda fica nulo (a saída o escreve como null: T-030).
        Item item = item(moeda("\"EURO\""));

        assertNull(item.moeda());
        assertEquals(new BigDecimal("10.00"), item.valorLancado());
    }

    @Test
    void rn001_o_primeiro_campo_que_falha_na_ordem_da_spec_da_a_mensagem() {
        // Ordem da seção 4: id, data, categoria, descricao, fornecedor, valor, moeda, tem_nota_fiscal.
        Item semId = EntradaDeTeste.itens("{\"data\": \"2026-07-10\", \"categoria\": \"alimentacao\","
                + " \"valor\": 10, \"moeda\": \"EURO\"}").get(0);
        Item semValor = EntradaDeTeste.itens("{\"id\": \"x\", \"data\": \"2026-07-10\","
                + " \"categoria\": \"alimentacao\", \"moeda\": \"EURO\"}").get(0);
        Item moedaAntesDaNota = EntradaDeTeste.itens(EntradaDeTeste.despesa("x", "2026-07-10", "alimentacao", "10",
                moeda("\"EURO\""), "\"tem_nota_fiscal\": \"sim\"")).get(0);

        assertTrue(semId.motivoInvalido().contains("id"), semId.motivoInvalido());
        assertTrue(semValor.motivoInvalido().contains("valor"), semValor.motivoInvalido());
        assertTrue(moedaAntesDaNota.motivoInvalido().contains("moeda"), moedaAntesDaNota.motivoInvalido());
    }

    @Test
    void rn015_elemento_que_nao_e_objeto_tem_moeda_nula() {
        Item item = EntradaDeTeste.itens("7").get(0);

        assertTrue(!item.valido());
        assertNull(item.moeda());
    }
}
