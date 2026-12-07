package reembolso;

import java.math.BigDecimal;

/**
 * Constantes da política de reembolso v3, num único lugar (plan.md, seção 4 e DT-004).
 * Os valores vêm da spec: seção 4 (detalhes de limite), RN-007, RN-010 e RN-011.
 * Os códigos de motivo entram junto com a estrutura do resultado (T-006).
 */
public final class Politica {

    /** Categorias reconhecidas, já normalizadas (RN-003). */
    public static final String CATEGORIA_ALIMENTACAO = "alimentacao";
    public static final String CATEGORIA_TRANSPORTE = "transporte_urbano";
    public static final String CATEGORIA_HOSPEDAGEM = "hospedagem";

    /** Limite diário de alimentação, por dia (RN-010). */
    public static final BigDecimal LIMITE_DIARIO_ALIMENTACAO = new BigDecimal("60.00");

    /** Limite diário de transporte urbano, por dia (RN-010). */
    public static final BigDecimal LIMITE_DIARIO_TRANSPORTE = new BigDecimal("80.00");

    /** Teto de hospedagem por diária (RN-011). */
    public static final BigDecimal TETO_HOSPEDAGEM_POR_DIARIA = new BigDecimal("250.00");

    /**
     * Fator aplicado aos limites diários de alimentação e transporte em dia de
     * viagem (RN-010). Não se aplica à hospedagem (RN-011).
     */
    public static final BigDecimal FATOR_DIA_DE_VIAGEM = new BigDecimal("1.5");

    /** Acima deste valor considerado, a nota fiscal é obrigatória (RN-007). */
    public static final BigDecimal LIMITE_NOTA_FISCAL = new BigDecimal("100.00");

    private Politica() {
    }

    /**
     * Diz se a categoria, já normalizada ({@link Normalizacao#normalizarCategoria}),
     * é uma das reconhecidas pela política (RN-003). A recusa das demais, com o
     * código {@code CATEGORIA_FORA_DA_POLITICA}, é a RN-005.
     */
    public static boolean categoriaReconhecida(String categoriaNormalizada) {
        return CATEGORIA_ALIMENTACAO.equals(categoriaNormalizada)
                || CATEGORIA_TRANSPORTE.equals(categoriaNormalizada)
                || CATEGORIA_HOSPEDAGEM.equals(categoriaNormalizada);
    }
}
