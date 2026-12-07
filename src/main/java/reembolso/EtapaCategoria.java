package reembolso;

/**
 * Etapa 3 da spec (seção 8), RN-005: categoria não reconhecida é recusada com
 * {@code CATEGORIA_FORA_DA_POLITICA}. A comparação usa a categoria já
 * normalizada (RN-003), então maiúsculas e espaços nas pontas não importam e
 * acentos, separadores diferentes e sinônimos não são reconhecidos (AMB-010).
 * Uma categoria vazia também não é reconhecida.
 */
public final class EtapaCategoria extends EtapaPorItem {

    @Override
    protected Decisao avaliar(Item item, Contexto contexto) {
        if (Politica.categoriaReconhecida(item.categoriaNormalizada())) {
            return null;
        }
        return Decisao.recusado(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, "RN-005",
                "Categoria fora da política: \"" + item.categoriaNormalizada() + "\"");
    }
}
