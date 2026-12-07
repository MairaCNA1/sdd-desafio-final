package reembolso;

import java.math.BigDecimal;

/**
 * Formatação de valores para as mensagens do resultado, com vírgula decimal,
 * como nos exemplos da spec ("limite diário de 60,00"). O JSON do resultado não
 * usa esta formatação: lá o número leva ponto (SerializadorResultado).
 */
final class Formato {

    private Formato() {
    }

    /** O valor com a vírgula decimal e sem notação científica. Exemplo: 100.01 vira "100,01". */
    static String dinheiro(BigDecimal valor) {
        return valor.toPlainString().replace('.', ',');
    }
}
