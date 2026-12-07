package reembolso;

/**
 * Erro que aborta o cálculo inteiro (RN-001, erros estruturais). Nenhum
 * resultado é produzido. A mensagem diz qual problema foi encontrado.
 * {@link Main} captura esta exceção, escreve a mensagem em stderr e sai com
 * código 1 (DT-008, implementado na T-019).
 */
public final class ErroEstrutural extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErroEstrutural(String mensagem) {
        super(mensagem);
    }

    public ErroEstrutural(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
