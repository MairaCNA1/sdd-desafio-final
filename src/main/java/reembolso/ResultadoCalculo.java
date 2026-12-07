package reembolso;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * O resultado de uma execução (spec, seção 4). O cálculo do total (RN-012) é
 * feito na T-016; aqui o total é um dado.
 *
 * @param colaboradorId repetido da entrada; nulo quando o colaborador está
 *     ausente, não é um objeto, ou o {@code id} dele está ausente ou não é texto
 * @param competencia repetida da entrada
 * @param totalReembolsavel soma dos {@code valor_aprovado}, com 2 casas
 * @param itens uma entrada por despesa, na mesma ordem da entrada
 */
public record ResultadoCalculo(
        String colaboradorId,
        YearMonth competencia,
        BigDecimal totalReembolsavel,
        List<ItemResultado> itens) {

    public ResultadoCalculo {
        itens = List.copyOf(itens);
    }
}
