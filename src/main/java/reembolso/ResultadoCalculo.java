package reembolso;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * O resultado de uma execução (spec, seção 4). O total reembolsável é a soma dos
 * valores aprovados (RN-012, {@link #de}).
 *
 * @param colaboradorId repetido da entrada; nulo quando o colaborador está
 *     ausente, não é um objeto, ou o {@code id} dele está ausente ou não é texto
 * @param competencia repetida da entrada
 * @param totalReembolsavel soma dos {@code valor_aprovado}, com 2 casas
 * @param politicaAplicada qual política valeu: versão, vigência, centro de custo e origem da tabela (RN-014)
 * @param itens uma entrada por despesa, na mesma ordem da entrada
 */
public record ResultadoCalculo(
        String colaboradorId,
        YearMonth competencia,
        BigDecimal totalReembolsavel,
        PoliticaAplicada politicaAplicada,
        List<ItemResultado> itens) {

    public ResultadoCalculo {
        itens = List.copyOf(itens);
    }

    /** O resultado sem informação de política (montado à mão nos testes de formato). */
    public ResultadoCalculo(String colaboradorId, YearMonth competencia, BigDecimal totalReembolsavel,
            List<ItemResultado> itens) {
        this(colaboradorId, competencia, totalReembolsavel, PoliticaAplicada.SEM_INFORMACAO, itens);
    }

    /**
     * Monta o resultado e calcula o total (RN-012): a soma dos {@code valor_aprovado}
     * de todos os itens, com 2 casas. O item recusado ou ignorado vale 0,00 e nada
     * soma. Sem itens, o total é 0,00. A soma é em decimal exato (DT-001).
     */
    public static ResultadoCalculo de(String colaboradorId, YearMonth competencia, PoliticaAplicada politicaAplicada,
            List<ItemResultado> itens) {
        BigDecimal total = Decisao.ZERO;
        for (ItemResultado item : itens) {
            total = total.add(item.valorAprovado());
        }
        return new ResultadoCalculo(colaboradorId, competencia, total, politicaAplicada, itens);
    }

    /** Como {@link #de(String, YearMonth, PoliticaAplicada, List)}, sem informação de política. */
    public static ResultadoCalculo de(String colaboradorId, YearMonth competencia, List<ItemResultado> itens) {
        return de(colaboradorId, competencia, PoliticaAplicada.SEM_INFORMACAO, itens);
    }
}
