package reembolso;

/**
 * Qual política valeu na execução (spec 2.0, seção 4: {@code politica_aplicada}).
 *
 * @param versao a versão do arquivo de política; nula se ausente
 * @param vigencia a vigência do arquivo de política; nula se ausente
 * @param centroCusto o centro de custo da entrada, sem espaços nas pontas; nulo se ausente, vazio ou
 *     que não seja texto
 * @param origem {@code CENTRO_CUSTO} se a tabela do centro foi usada, {@code PADRAO} caso contrário
 */
public record PoliticaAplicada(String versao, String vigencia, String centroCusto,
        PoliticaReembolso.Origem origem) {

    /** A política que valeu: a lida do arquivo e a tabela escolhida para o colaborador (RN-014). */
    public static PoliticaAplicada de(PoliticaReembolso politica, PoliticaReembolso.TabelaAplicavel tabela) {
        return new PoliticaAplicada(politica.versao(), politica.vigencia(), tabela.centroCusto(), tabela.origem());
    }

    /** Sem informação de política (resultados montados à mão nos testes): tabela padrão, sem versão. */
    static final PoliticaAplicada SEM_INFORMACAO = new PoliticaAplicada(null, null, null,
            PoliticaReembolso.Origem.PADRAO);
}
