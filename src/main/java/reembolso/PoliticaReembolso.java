package reembolso;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

/**
 * A política de reembolso lida do arquivo (spec 2.0, RN-014; plano DT-012).
 * Modelo imutável: nenhum limite fica no código. A escolha da tabela por centro
 * de custo é a T-023, e as etapas passam a consultá-la nas T-024 a T-026.
 *
 * <p>Convive com {@link Politica} (constantes da v3) até essas tasks a aposentarem.
 */
public final class PoliticaReembolso {

    /** Como o limite de uma categoria é aplicado (spec, seção 4). */
    public enum Periodicidade {
        /** Limite por dia, somado entre os itens da categoria (RN-010). */
        DIA,
        /** Limite por diária de hospedagem (RN-011). */
        DIARIA
    }

    /** Uma categoria da tabela: limite em reais (0,00 = não reembolsável) e periodicidade. */
    public record Regra(BigDecimal limite, Periodicidade periodicidade) {
    }

    /** De onde veio a tabela que valeu (spec, seção 4: {@code politica_aplicada.origem}). */
    public enum Origem {
        CENTRO_CUSTO("centro_custo"),
        PADRAO("padrao");

        private final String texto;

        Origem(String texto) {
            this.texto = texto;
        }

        /** O valor escrito na saída. */
        public String texto() {
            return texto;
        }
    }

    /**
     * A tabela de limites que vale para o colaborador (RN-014).
     *
     * @param regras categoria normalizada → regra
     * @param origem {@code CENTRO_CUSTO} quando a tabela é a do centro, {@code PADRAO} caso contrário
     * @param centroCusto o centro de custo da entrada, sem espaços nas pontas; nulo se ausente, vazio ou
     *     que não seja texto
     */
    public record TabelaAplicavel(Map<String, Regra> regras, Origem origem, String centroCusto) {

        /** A regra da categoria (já normalizada), ou nulo se a tabela não a lista (RN-005). */
        public Regra regra(String categoriaNormalizada) {
            return regras.get(categoriaNormalizada);
        }
    }

    private final String versao;
    private final String vigencia;
    private final Map<String, Regra> padrao;
    private final Map<String, Map<String, Regra>> centrosCusto;
    private final BigDecimal notaFiscalObrigatoriaAcimaDe;
    private final BigDecimal acrescimoEmViagemPercentual;

    PoliticaReembolso(String versao, String vigencia, Map<String, Regra> padrao,
            Map<String, Map<String, Regra>> centrosCusto, BigDecimal notaFiscalObrigatoriaAcimaDe,
            BigDecimal acrescimoEmViagemPercentual) {
        this.versao = versao;
        this.vigencia = vigencia;
        this.padrao = Map.copyOf(padrao);
        this.centrosCusto = Map.copyOf(centrosCusto);
        this.notaFiscalObrigatoriaAcimaDe = notaFiscalObrigatoriaAcimaDe;
        this.acrescimoEmViagemPercentual = acrescimoEmViagemPercentual;
    }

    /** Informativa (nula se ausente ou que não seja texto). */
    public String versao() {
        return versao;
    }

    /** Informativa (nula se ausente ou que não seja texto). */
    public String vigencia() {
        return vigencia;
    }

    /** Tabela padrão. A chave é a categoria normalizada (RN-003). */
    public Map<String, Regra> padrao() {
        return padrao;
    }

    /** Tabelas por centro de custo. A chave é o nome sem espaços nas pontas e em minúsculas. */
    public Map<String, Map<String, Regra>> centrosCusto() {
        return centrosCusto;
    }

    /** Valor, em reais, acima do qual a nota é obrigatória (RN-007). */
    public BigDecimal notaFiscalObrigatoriaAcimaDe() {
        return notaFiscalObrigatoriaAcimaDe;
    }

    /** Acréscimo, em %, sobre alimentação e transporte em dia de viagem (RN-010). */
    public BigDecimal acrescimoEmViagemPercentual() {
        return acrescimoEmViagemPercentual;
    }

    /**
     * RN-014: a tabela aplicável é a do centro de custo, se ele consta na política, e a
     * padrão em qualquer outro caso (centro ausente, nulo, vazio, que não é texto, ou que
     * não consta). A tabela do centro substitui a padrão por inteiro, sem herdar (AMB-018).
     *
     * @param centroCusto o valor de {@code colaborador.centro_custo}, ou nulo se o campo não existe
     */
    public TabelaAplicavel escolher(JsonNode centroCusto) {
        if (centroCusto == null || !centroCusto.isTextual() || centroCusto.textValue().isBlank()) {
            return new TabelaAplicavel(padrao, Origem.PADRAO, null);
        }
        String nome = centroCusto.textValue().strip();
        Map<String, Regra> doCentro = centrosCusto.get(chaveCentroCusto(nome));
        return doCentro != null
                ? new TabelaAplicavel(doCentro, Origem.CENTRO_CUSTO, nome)
                : new TabelaAplicavel(padrao, Origem.PADRAO, nome);
    }

    /** Chave de comparação do centro de custo: ignora maiúsculas e espaços nas pontas (AMB-017). */
    static String chaveCentroCusto(String nome) {
        return nome.strip().toLowerCase(Locale.ROOT);
    }
}
