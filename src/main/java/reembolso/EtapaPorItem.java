package reembolso;

/**
 * Etapa cuja regra olha cada item sozinho. Só percorre itens em avaliação e
 * deixa passar, ainda em avaliação, o item para o qual {@link #avaliar}
 * devolve nulo.
 */
public abstract class EtapaPorItem implements Etapa {

    @Override
    public final void aplicar(Contexto contexto) {
        for (int i = 0; i < contexto.itens().size(); i++) {
            if (!contexto.emAvaliacao(i)) {
                continue;
            }
            Decisao decisao = avaliar(contexto.itens().get(i), contexto);
            if (decisao != null) {
                contexto.decidir(i, decisao);
            }
        }
    }

    /**
     * @return a decisão, se a regra decide o item; nulo, se o item segue para a próxima etapa
     */
    protected abstract Decisao avaliar(Item item, Contexto contexto);
}
