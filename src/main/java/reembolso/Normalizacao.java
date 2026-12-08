package reembolso;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Normalização dos dados de entrada (etapa 1 da spec, seção 8): o
 * arredondamento do valor (RN-002) e a normalização da categoria (RN-003).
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

    /**
     * RN-015: o valor considerado de uma despesa em moeda estrangeira. Converte o valor exato
     * ({@code valor lançado × taxa}) e arredonda uma só vez, a 2 casas, meio para cima (AMB-026).
     * Arredondar o lançado antes de converter daria outro resultado.
     */
    public static BigDecimal converter(BigDecimal valorLancado, BigDecimal taxa) {
        return arredondar(valorLancado.multiply(taxa));
    }

    /**
     * RN-003: a categoria é comparada ignorando maiúsculas e espaços nas pontas,
     * e nada além disso. Não remove acentos, não troca separadores e não
     * reconhece sinônimos (AMB-010). A conversão para minúsculas não depende do
     * idioma da máquina.
     */
    public static String normalizarCategoria(String categoria) {
        return categoria.strip().toLowerCase(Locale.ROOT);
    }

    /**
     * RN-008: o fornecedor é comparado ignorando maiúsculas e espaços nas
     * pontas, e nada além disso. Só vale para fornecedor presente: o ausente ou
     * vazio nunca entra na comparação.
     */
    public static String normalizarFornecedor(String fornecedor) {
        return fornecedor.strip().toLowerCase(Locale.ROOT);
    }
}
