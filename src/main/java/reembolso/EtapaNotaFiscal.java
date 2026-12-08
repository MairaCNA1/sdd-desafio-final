package reembolso;

import java.math.BigDecimal;

/**
 * Etapa 5 da spec (seção 8), RN-007: se o valor considerado for maior que
 * o valor da política (100,00 na v4, igual para todos os centros de custo) e não houver nota fiscal (ausente = falso), a despesa é recusada
 * integralmente com {@code SEM_NOTA_FISCAL}. "Acima de" é literal: 100,00 não
 * exige nota (AMB-005), e a nota é por despesa. O valor comparado é o
 * considerado, já arredondado (RN-002).
 */
public final class EtapaNotaFiscal extends EtapaPorItem {

    @Override
    protected Decisao avaliar(Item item, Contexto contexto) {
        BigDecimal limite = contexto.politica().notaFiscalObrigatoriaAcimaDe();
        boolean exigeNota = item.valorConsiderado().compareTo(limite) > 0;
        if (!exigeNota || item.temNotaFiscal()) {
            return null;
        }
        return Decisao.recusado(CodigoMotivo.SEM_NOTA_FISCAL, "RN-007",
                "Valor " + Formato.dinheiro(item.valorConsiderado()) + " acima de "
                        + Formato.dinheiro(limite) + " exige nota fiscal");
    }
}
