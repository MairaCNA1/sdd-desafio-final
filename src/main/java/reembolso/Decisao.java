package reembolso;

import java.math.BigDecimal;

/**
 * A decisão sobre um item: status, valor aprovado, motivo e detalhes (plan.md,
 * seção 3). Um item que ainda não tem decisão está "em avaliação".
 *
 * @param status o status do item
 * @param valorAprovado valor reembolsável, com 2 casas
 * @param motivo a justificativa. Sempre presente
 * @param detalhes detalhes do limite, quando aplicável; nulo quando não há
 */
public record Decisao(Status status, BigDecimal valorAprovado, Motivo motivo, Detalhes detalhes) {

    /** Valor aprovado de um item recusado ou ignorado. */
    public static final BigDecimal ZERO = new BigDecimal("0.00");

    /** Item recusado por uma regra: {@code recusado} e aprovado 0,00. */
    public static Decisao recusado(CodigoMotivo codigo, String regra, String mensagem) {
        return new Decisao(Status.RECUSADO, ZERO, new Motivo(codigo, regra, mensagem), null);
    }

    /** Item recusado por uma regra de limite (RN-010): {@code recusado}, aprovado 0,00 e detalhes (D-008). */
    public static Decisao recusado(CodigoMotivo codigo, String regra, String mensagem, Detalhes detalhes) {
        return new Decisao(Status.RECUSADO, ZERO, new Motivo(codigo, regra, mensagem), detalhes);
    }

    /** Item pago por inteiro por uma regra de limite (RN-010, RN-011): {@code aprovado}, com detalhes (D-008). */
    public static Decisao aprovado(BigDecimal valorAprovado, CodigoMotivo codigo, String regra, String mensagem,
            Detalhes detalhes) {
        return new Decisao(Status.APROVADO, valorAprovado, new Motivo(codigo, regra, mensagem), detalhes);
    }

    /** Item pago em parte, cortado por um limite (RN-010, RN-011): {@code aprovado_parcial}, com detalhes (D-008). */
    public static Decisao aprovadoParcial(BigDecimal valorAprovado, CodigoMotivo codigo, String regra,
            String mensagem, Detalhes detalhes) {
        return new Decisao(Status.APROVADO_PARCIAL, valorAprovado, new Motivo(codigo, regra, mensagem), detalhes);
    }

    /** Estorno (RN-004): {@code ignorado} e aprovado 0,00. */
    public static Decisao ignorado(CodigoMotivo codigo, String regra, String mensagem) {
        return new Decisao(Status.IGNORADO, ZERO, new Motivo(codigo, regra, mensagem), null);
    }

    /** Item {@code DADO_INVALIDO} (RN-001): recusado, e a mensagem diz qual campo falhou. */
    public static Decisao dadoInvalido(String mensagem) {
        return recusado(CodigoMotivo.DADO_INVALIDO, "RN-001", mensagem);
    }
}
