package reembolso;

/**
 * Justificativa da decisão sobre um item. Sempre presente, inclusive nos itens
 * aprovados (spec, seção 4).
 *
 * @param codigo o código do motivo
 * @param regra a regra que decidiu, por exemplo {@code "RN-010"}
 * @param mensagem texto para a pessoa que lê o resultado
 */
public record Motivo(CodigoMotivo codigo, String regra, String mensagem) {
}
