package reembolso;

/**
 * Códigos de motivo da saída (spec, seção 4). O nome da constante é o texto
 * que vai para a saída. A regra de cada código está no comentário.
 */
public enum CodigoMotivo {

    /** RN-010 ou RN-011: o valor coube no limite. */
    DENTRO_DO_LIMITE,

    /** RN-001: dado inválido no item. */
    DADO_INVALIDO,

    /** RN-004: estorno. */
    ESTORNO_IGNORADO,

    /** RN-005: categoria não reconhecida. */
    CATEGORIA_FORA_DA_POLITICA,

    /** RN-006: data fora do período. */
    FORA_DO_PERIODO,

    /** RN-007: acima de 100,00 sem nota fiscal. */
    SEM_NOTA_FISCAL,

    /** RN-008: duplicata de uma despesa já aceita. */
    DUPLICATA,

    /** RN-010, parcial: excedente cortado ao limite diário. */
    LIMITE_DIARIO,

    /** RN-010, recusado: limite diário já consumido. */
    LIMITE_DIARIO_ESGOTADO,

    /** RN-011, parcial: excedente cortado ao teto de hospedagem. */
    LIMITE_HOSPEDAGEM,

    /** RN-015: moeda sem taxa de câmbio na data da despesa nem antes dela. */
    TAXA_DE_CAMBIO_AUSENTE
}
