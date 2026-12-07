package reembolso;

import java.math.BigDecimal;

/**
 * A decisão sobre um item, na forma em que vai para a saída (spec, seção 4).
 *
 * @param posicao posição na lista de entrada, a partir de 1. Presente em todo item
 * @param id identificação da despesa; nulo quando ausente ou inválida na entrada
 * @param categoria categoria já normalizada; nula quando ausente
 * @param valorLancado valor original; nulo quando ausente ou inválido
 * @param valorConsiderado valor após o arredondamento a 2 casas; nulo quando o valor está ausente ou inválido
 * @param valorAprovado valor reembolsável do item
 * @param status o status do item
 * @param motivo a justificativa. Sempre presente
 * @param detalhes detalhes do limite, quando aplicável; nulo quando não há
 */
public record ItemResultado(
        int posicao,
        String id,
        String categoria,
        BigDecimal valorLancado,
        BigDecimal valorConsiderado,
        BigDecimal valorAprovado,
        Status status,
        Motivo motivo,
        Detalhes detalhes) {

    /**
     * Junta o item e a decisão sobre ele. Os campos do item que estavam ausentes
     * ou inválidos continuam nulos.
     */
    public static ItemResultado de(Item item, Decisao decisao) {
        return new ItemResultado(
                item.posicao(),
                item.id(),
                item.categoriaNormalizada(),
                item.valorLancado(),
                item.valorConsiderado(),
                decisao.valorAprovado(),
                decisao.status(),
                decisao.motivo(),
                decisao.detalhes());
    }

    /**
     * Item {@code DADO_INVALIDO} (RN-001): {@code recusado}, {@code valor_aprovado}
     * 0,00, e a mensagem do motivo diz qual campo falhou.
     *
     * @throws IllegalArgumentException se o item for válido
     */
    public static ItemResultado deItemInvalido(Item item) {
        if (item.valido()) {
            throw new IllegalArgumentException("O item " + item.posicao() + " é válido");
        }
        return de(item, Decisao.dadoInvalido(item.motivoInvalido()));
    }
}
