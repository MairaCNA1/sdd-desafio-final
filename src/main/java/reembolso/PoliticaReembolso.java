package reembolso;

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

    /** Chave de comparação do centro de custo: ignora maiúsculas e espaços nas pontas (AMB-017). */
    static String chaveCentroCusto(String nome) {
        return nome.strip().toLowerCase(Locale.ROOT);
    }
}
