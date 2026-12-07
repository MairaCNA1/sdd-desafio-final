package reembolso;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Normalização dos dados de entrada (etapa 1 da spec, seção 8).
 * Nesta task (T-002) só existe o arredondamento da RN-002; a categoria (RN-003)
 * entra na T-005.
 */
public final class Normalizacao {

    /** Casas decimais do dinheiro depois da etapa 1. */
    public static final int CASAS_DECIMAIS = 2;

    private Normalizacao() {
    }

    /**
     * RN-002: o valor considerado é o valor lançado arredondado a 2 casas, meio
     * para cima. A conta é feita em decimal exato, nunca em ponto flutuante (DT-001).
     */
    public static BigDecimal arredondar(BigDecimal valorLancado) {
        return valorLancado.setScale(CASAS_DECIMAIS, RoundingMode.HALF_UP);
    }
}
