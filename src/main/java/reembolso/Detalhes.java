package reembolso;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Detalhes opcionais de um item na saída (spec, seção 4). Cada categoria tem os seus.
 * A regra de quando preencher é das tasks dos limites (RN-010 e RN-011).
 */
public sealed interface Detalhes {

    /**
     * Alimentação e transporte.
     *
     * @param limiteAplicado o limite do dia: 60,00 ou 80,00, e 90,00 ou 120,00 em dia de viagem
     * @param diaDeViagem se o dia é coberto por uma hospedagem (RN-009)
     */
    record LimiteDiario(BigDecimal limiteAplicado, boolean diaDeViagem) implements Detalhes {
    }

    /**
     * Hospedagem.
     *
     * @param limiteAplicado o teto: N × 250,00
     * @param diariasConsideradas o N lido da descrição (RN-011). Sem limite de tamanho, como o N lido
     */
    record LimiteHospedagem(BigDecimal limiteAplicado, BigInteger diariasConsideradas) implements Detalhes {
    }
}
