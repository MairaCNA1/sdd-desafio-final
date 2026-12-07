package reembolso;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Período de competência da entrada: o mês de competência e os limites
 * inclusivos {@code inicio} e {@code fim} (spec, seção 4).
 */
public record Periodo(YearMonth competencia, LocalDate inicio, LocalDate fim) {
}
