package reembolso;

/**
 * Etapa 2 da spec (seção 8), RN-004: valor considerado negativo é um estorno.
 * Fica {@code ignorado}, com aprovado 0,00, e não afeta limites, duplicatas nem
 * total, porque a decisão o tira da avaliação das etapas seguintes.
 */
public final class EtapaEstorno extends EtapaPorItem {

    @Override
    protected Decisao avaliar(Item item, Contexto contexto) {
        // O valor considerado é o valor lançado já arredondado (RN-002).
        // -0,004 arredonda para 0,00 e, por isso, não é estorno.
        if (item.valorConsiderado().signum() < 0) {
            return Decisao.ignorado(CodigoMotivo.ESTORNO_IGNORADO, "RN-004",
                    "Estorno ignorado: valor negativo não é reembolsável nem afeta limites ou total");
        }
        return null;
    }
}
