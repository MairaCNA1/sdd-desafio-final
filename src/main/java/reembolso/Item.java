package reembolso;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Uma despesa da entrada, depois da validação (RN-001). Os campos que não
 * puderam ser lidos (ausentes ou inválidos) ficam nulos, cada um de forma
 * independente: um item sem {@code id} continua com o {@code valorLancado}, se
 * o valor era válido (spec, RN-001).
 *
 * @param posicao posição na lista de entrada, a partir de 1
 * @param id identificação; nulo se ausente ou inválida
 * @param categoria categoria como veio na entrada; nula se ausente ou não for texto
 * @param categoriaNormalizada categoria sem maiúsculas e sem espaços nas pontas
 *     (RN-003); nula se a categoria é nula. Também existe em item inválido
 * @param data data da despesa; nula se ausente ou inválida
 * @param descricao descrição; vazia ("") se ausente ou vazia, nunca nula
 * @param fornecedor fornecedor; nulo se ausente ou vazio (RN-008: nunca é duplicata)
 * @param valorLancado valor original, em decimal exato; nulo se ausente ou inválido
 * @param valorConsiderado valor em reais, arredondado a 2 casas (RN-002 e RN-015); nulo se o valor
 *     lançado é nulo, se a moeda é inválida ou se não há taxa de câmbio
 * @param moeda código da moeda do valor, em maiúsculas (RN-015); {@code BRL} se a entrada não a traz
 *     ou a traz vazia; nulo se inválida (e então o item é {@code DADO_INVALIDO})
 * @param taxaAplicada taxa usada na conversão para reais, como está no arquivo de câmbio (RN-015);
 *     1,00 para {@code BRL}; nula se a moeda é inválida, se não há taxa ou se a data é inválida (AMB-030)
 * @param temNotaFiscal indicador de nota fiscal; falso se ausente
 * @param motivoInvalido mensagem do primeiro campo que falhou; nulo se o item é válido
 */
public record Item(
        int posicao,
        String id,
        String categoria,
        String categoriaNormalizada,
        LocalDate data,
        String descricao,
        String fornecedor,
        BigDecimal valorLancado,
        BigDecimal valorConsiderado,
        String moeda,
        BigDecimal taxaAplicada,
        boolean temNotaFiscal,
        String motivoInvalido) {

    /** O item com a taxa de câmbio e o valor já convertido para reais (RN-015). */
    public Item comConversao(BigDecimal taxa, BigDecimal valorEmReais) {
        return new Item(posicao, id, categoria, categoriaNormalizada, data, descricao, fornecedor, valorLancado,
                valorEmReais, moeda, taxa, temNotaFiscal, motivoInvalido);
    }

    /** Um item inválido ({@code DADO_INVALIDO}) não entra em nenhum cálculo. */
    public boolean valido() {
        return motivoInvalido == null;
    }
}
