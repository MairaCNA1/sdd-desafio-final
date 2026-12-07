package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * RN-002 (arredondamento na entrada) e AMB-008. Os resultados esperados vêm da
 * spec: 33,333 → 33,33 (d-011), 10,005 → 10,01 e 100,004 → 100,00.
 */
class Rn002ArredondamentoTest {

    /** Lê um valor escrito no JSON e aplica o arredondamento, como o motor fará. */
    private static BigDecimal consideradoDe(String valorNoJson) throws Exception {
        JsonNode raiz = LeitorJson.ler("{\"valor\": " + valorNoJson + "}");
        return Normalizacao.arredondar(raiz.get("valor").decimalValue());
    }

    @Test
    void rn002_arredonda_33_333_para_33_33() throws Exception {
        assertEquals(new BigDecimal("33.33"), consideradoDe("33.333"));
    }

    @Test
    void rn002_arredonda_10_005_para_10_01() throws Exception {
        // Meio para cima. Com ponto flutuante, 10.005 seria guardado como 10.00499999...
        assertEquals(new BigDecimal("10.01"), consideradoDe("10.005"));
    }

    @Test
    void rn002_arredonda_100_004_para_100_00() throws Exception {
        assertEquals(new BigDecimal("100.00"), consideradoDe("100.004"));
    }

    @Test
    void rn002_leitura_preserva_casas_decimais_da_entrada() throws Exception {
        JsonNode raiz = LeitorJson.ler(
                "{\"a\": 33.333, \"b\": 10.005, \"c\": 10.50, \"d\": 72.50, \"e\": 100,"
                        + " \"f\": 10.0050000000000000001}");

        // Três casas continuam três casas, sem passar por ponto flutuante.
        assertEquals("33.333", raiz.get("a").decimalValue().toPlainString());
        assertEquals("10.005", raiz.get("b").decimalValue().toPlainString());
        // Zeros finais não são removidos.
        assertEquals("10.50", raiz.get("c").decimalValue().toPlainString());
        assertEquals("72.50", raiz.get("d").decimalValue().toPlainString());
        // Inteiro continua inteiro.
        assertEquals("100", raiz.get("e").decimalValue().toPlainString());
        // Um decimal longo, que o ponto flutuante não guarda sem perda, sai idêntico.
        assertEquals("10.0050000000000000001", raiz.get("f").decimalValue().toPlainString());
    }

    @Test
    void rn002_exemplo_oficial_d011_33_333_vira_33_33() throws Exception {
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        JsonNode despesas = LeitorJson.ler(texto).get("despesas");

        JsonNode d011 = null;
        for (JsonNode despesa : despesas) {
            if ("d-011".equals(despesa.get("id").asText())) {
                d011 = despesa;
            }
        }

        assertTrue(d011 != null, "o exemplo oficial deve conter a despesa d-011");
        assertEquals(new BigDecimal("33.333"), d011.get("valor").decimalValue());
        assertEquals(new BigDecimal("33.33"), Normalizacao.arredondar(d011.get("valor").decimalValue()));
    }
}
