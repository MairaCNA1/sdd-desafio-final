package reembolso;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.JsonNodeFeature;

/**
 * Lê um texto JSON como árvore, guardando os números exatamente como estão
 * escritos (DT-001). Não faz I/O de arquivo: quem lê o arquivo é {@link Main}.
 *
 * <p>Os números não inteiros viram decimal exato, e não ponto flutuante, porque
 * a RN-002 exige 10,005 → 10,01, e o {@code double} guarda 10,005 como
 * 10,00499999... Os zeros finais não são removidos, então 10.50 continua com
 * duas casas.
 */
public final class LeitorJson {

    private static final ObjectMapper MAPEADOR = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .configure(JsonNodeFeature.STRIP_TRAILING_BIGDECIMAL_ZEROES, false);

    private LeitorJson() {
    }

    /**
     * @throws JsonProcessingException se o texto não for um JSON bem formado.
     *     A tradução para erro estrutural da RN-001 é feita na T-003.
     */
    public static JsonNode ler(String json) throws JsonProcessingException {
        return MAPEADOR.readTree(json);
    }
}
