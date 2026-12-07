package reembolso;

/**
 * Etapa 4 da spec (seção 8), RN-006: a despesa só segue se
 * {@code inicio <= data <= fim}, com extremos inclusivos. Caso contrário é
 * recusada com {@code FORA_DO_PERIODO}. A data da despesa vale como data de
 * lançamento (AMB-007).
 */
public final class EtapaPeriodo extends EtapaPorItem {

    @Override
    protected Decisao avaliar(Item item, Contexto contexto) {
        Periodo periodo = contexto.periodo();
        boolean dentro = !item.data().isBefore(periodo.inicio()) && !item.data().isAfter(periodo.fim());
        if (dentro) {
            return null;
        }
        return Decisao.recusado(CodigoMotivo.FORA_DO_PERIODO, "RN-006",
                "Data " + item.data() + " fora do período de " + periodo.inicio() + " a " + periodo.fim());
    }
}
