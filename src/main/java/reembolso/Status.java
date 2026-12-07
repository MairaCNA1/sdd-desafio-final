package reembolso;

/**
 * Status de cada item no resultado (spec, seção 4). O texto de {@link #codigo()}
 * é o que vai para a saída.
 */
public enum Status {

    /** O valor aprovado é igual ao considerado (inclusive 0,00 para valor zero). */
    APROVADO("aprovado"),

    /** 0 &lt; aprovado &lt; considerado. */
    APROVADO_PARCIAL("aprovado_parcial"),

    /** O aprovado é 0,00 por uma regra de recusa. */
    RECUSADO("recusado"),

    /** Estorno (RN-004). */
    IGNORADO("ignorado");

    private final String codigo;

    Status(String codigo) {
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
