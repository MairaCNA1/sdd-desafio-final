package reembolso;

import java.util.List;

/**
 * O estado de uma execução enquanto as etapas rodam: o período, os itens na
 * ordem da entrada e a decisão de cada um. Um item sem decisão está "em
 * avaliação". Uma vez decidido, o item não é decidido de novo: é isso que faz
 * "a primeira decisão vencer" (spec, seção 8; DT-003).
 *
 * <p>Os itens são identificados pelo índice na lista (a {@code posicao} menos 1).
 */
public final class Contexto {

    private final Periodo periodo;
    private final List<Item> itens;
    private final PoliticaReembolso politica;
    private final PoliticaReembolso.TabelaAplicavel tabela;
    private final Decisao[] decisoes;

    public Contexto(Periodo periodo, List<Item> itens, PoliticaReembolso politica,
            PoliticaReembolso.TabelaAplicavel tabela) {
        this.periodo = periodo;
        this.itens = List.copyOf(itens);
        this.politica = politica;
        this.tabela = tabela;
        this.decisoes = new Decisao[itens.size()];
    }

    /** A política lida do arquivo (RN-014). */
    public PoliticaReembolso politica() {
        return politica;
    }

    /** A tabela de limites que vale para o colaborador desta execução (RN-014). */
    public PoliticaReembolso.TabelaAplicavel tabela() {
        return tabela;
    }

    /** A regra da categoria (já normalizada) na tabela aplicável, ou nulo se ela não a lista. */
    public PoliticaReembolso.Regra regra(String categoriaNormalizada) {
        return tabela.regra(categoriaNormalizada);
    }

    public Periodo periodo() {
        return periodo;
    }

    /** Os itens, na ordem da entrada. */
    public List<Item> itens() {
        return itens;
    }

    /** Um item está em avaliação enquanto nenhuma etapa o decidiu. */
    public boolean emAvaliacao(int indice) {
        return decisoes[indice] == null;
    }

    /** A decisão do item, ou nulo se ele ainda está em avaliação. */
    public Decisao decisao(int indice) {
        return decisoes[indice];
    }

    /**
     * Registra a decisão de um item.
     *
     * @throws IllegalStateException se o item já foi decidido por uma etapa anterior
     */
    public void decidir(int indice, Decisao decisao) {
        if (decisoes[indice] != null) {
            throw new IllegalStateException("O item " + itens.get(indice).posicao() + " já foi decidido");
        }
        decisoes[indice] = decisao;
    }
}
