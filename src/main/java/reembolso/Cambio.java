package reembolso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

/**
 * As taxas de câmbio lidas do arquivo (spec 2.0, RN-015; plano DT-013): para cada data de cotação,
 * a taxa de cada moeda, em reais por uma unidade da moeda. Modelo imutável.
 *
 * <p>A taxa de uma despesa é a da data dela. Sem cotação nesse dia (fim de semana, feriado), vale a
 * mais recente anterior que traga aquela moeda, de qualquer idade (AMB-024). {@code BRL} vale 1,00 e
 * nunca consulta as taxas (AMB-025). O sistema não estima taxa: sem uma, a resposta é vazia.
 */
public final class Cambio {

    /** A moeda dos limites e da saída (spec, RN-015). */
    public static final String BRL = "BRL";

    /** A taxa de {@code BRL}: 1,00. */
    public static final BigDecimal TAXA_BRL = new BigDecimal("1.00");

    private static final Cambio VAZIO = new Cambio(new TreeMap<>());

    private final NavigableMap<LocalDate, Map<String, BigDecimal>> taxas;

    Cambio(NavigableMap<LocalDate, Map<String, BigDecimal>> taxas) {
        NavigableMap<LocalDate, Map<String, BigDecimal>> copia = new TreeMap<>();
        taxas.forEach((data, porMoeda) -> copia.put(data, Map.copyOf(porMoeda)));
        this.taxas = copia;
    }

    /** Sem arquivo de câmbio: só {@code BRL} tem taxa (spec, seção 4: o arquivo é opcional). */
    public static Cambio vazio() {
        return VAZIO;
    }

    /**
     * A taxa a usar para a moeda na data da despesa.
     *
     * @param moeda o código já normalizado (maiúsculas, três letras)
     * @return 1,00 para {@code BRL}; a taxa da data, ou a mais recente anterior, para as demais; vazio se
     *     não há nenhuma
     */
    public Optional<BigDecimal> taxa(String moeda, LocalDate data) {
        if (BRL.equals(moeda)) {
            return Optional.of(TAXA_BRL);
        }
        for (Map<String, BigDecimal> cotacao : taxas.headMap(data, true).descendingMap().values()) {
            BigDecimal taxa = cotacao.get(moeda.toUpperCase(Locale.ROOT));
            if (taxa != null) {
                return Optional.of(taxa);
            }
        }
        return Optional.empty();
    }
}
