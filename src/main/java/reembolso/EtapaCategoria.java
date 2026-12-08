package reembolso;

/**
 * Etapa 3 da spec (seção 8), RN-005: a categoria que não consta na tabela de limites
 * aplicável (RN-014), ou que consta com limite 0,00 (categoria não reembolsável), é
 * recusada com {@code CATEGORIA_FORA_DA_POLITICA}, inclusive para valor 0,00 (AMB-019).
 * A comparação usa a categoria já normalizada (RN-003), então maiúsculas e espaços nas
 * pontas não importam e acentos, separadores diferentes e sinônimos não são reconhecidos
 * (AMB-010). Uma categoria vazia também não é reconhecida. A tabela do centro de custo
 * substitui a padrão, sem herdar (AMB-018): a categoria que ela não lista é recusada.
 */
public final class EtapaCategoria extends EtapaPorItem {

    @Override
    protected Decisao avaliar(Item item, Contexto contexto) {
        PoliticaReembolso.Regra regra = contexto.regra(item.categoriaNormalizada());
        if (regra != null && regra.limite().signum() > 0) {
            return null;
        }
        String motivo = regra == null
                ? "Categoria fora da política: \"" + item.categoriaNormalizada() + "\""
                : "Categoria fora da política: \"" + item.categoriaNormalizada()
                        + "\" não é reembolsável (limite 0,00)";
        return Decisao.recusado(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, "RN-005", motivo + centroDeCusto(contexto));
    }

    /** Quando a tabela é a de um centro de custo, a mensagem diz qual (spec, RN-005). */
    private static String centroDeCusto(Contexto contexto) {
        PoliticaReembolso.TabelaAplicavel tabela = contexto.tabela();
        return tabela.origem() == PoliticaReembolso.Origem.CENTRO_CUSTO
                ? " no centro de custo " + tabela.centroCusto()
                : "";
    }
}
