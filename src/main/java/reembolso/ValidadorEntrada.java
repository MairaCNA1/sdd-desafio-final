package reembolso;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Etapa 0 da spec (seção 8): validação da entrada (RN-001).
 * Nesta task (T-003) só existem os erros estruturais, que abortam tudo. A
 * validação de cada despesa (erros de item e {@code DADO_INVALIDO}) entra na T-004.
 */
public final class ValidadorEntrada {

    private static final Pattern FORMATO_COMPETENCIA = Pattern.compile("\\d{4}-\\d{2}");
    private static final Pattern FORMATO_DATA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private ValidadorEntrada() {
    }

    /**
     * Valida a estrutura da entrada e devolve o período.
     *
     * @throws ErroEstrutural se {@code periodo} estiver ausente, nulo ou de tipo
     *     errado; se {@code competencia} não for um texto {@code AAAA-MM}; se
     *     {@code inicio} ou {@code fim} estiverem ausentes, vazios ou não forem
     *     uma data de calendário {@code AAAA-MM-DD}; se {@code inicio} for
     *     posterior a {@code fim}; se o mês de {@code inicio} ou o de {@code fim}
     *     for diferente de {@code competencia}; ou se {@code despesas} estiver
     *     ausente, nulo ou não for uma lista. Uma lista vazia é válida.
     */
    public static Periodo validarEstrutura(JsonNode raiz) {
        if (raiz == null || !raiz.isObject()) {
            throw new ErroEstrutural(
                    "Entrada inválida: o arquivo deve conter um objeto JSON com 'periodo' e 'despesas'");
        }

        JsonNode periodo = raiz.get("periodo");
        if (periodo == null || periodo.isNull()) {
            throw new ErroEstrutural("Campo obrigatório ausente: periodo");
        }
        if (!periodo.isObject()) {
            throw new ErroEstrutural("Campo 'periodo' deve ser um objeto");
        }

        YearMonth competencia = lerCompetencia(periodo.get("competencia"));
        LocalDate inicio = lerData(periodo.get("inicio"), "periodo.inicio");
        LocalDate fim = lerData(periodo.get("fim"), "periodo.fim");

        if (inicio.isAfter(fim)) {
            throw new ErroEstrutural(
                    "Período inválido: 'inicio' (" + inicio + ") é posterior a 'fim' (" + fim + ")");
        }
        if (!YearMonth.from(inicio).equals(competencia)) {
            throw new ErroEstrutural("Período inválido: o mês de 'inicio' (" + inicio
                    + ") é diferente da competência " + competencia);
        }
        if (!YearMonth.from(fim).equals(competencia)) {
            throw new ErroEstrutural("Período inválido: o mês de 'fim' (" + fim
                    + ") é diferente da competência " + competencia);
        }

        JsonNode despesas = raiz.get("despesas");
        if (despesas == null || despesas.isNull()) {
            throw new ErroEstrutural("Campo obrigatório ausente: despesas");
        }
        if (!despesas.isArray()) {
            throw new ErroEstrutural("Campo 'despesas' deve ser uma lista");
        }

        return new Periodo(competencia, inicio, fim);
    }

    private static YearMonth lerCompetencia(JsonNode no) {
        if (no == null || no.isNull()) {
            throw new ErroEstrutural("Campo obrigatório ausente: periodo.competencia");
        }
        if (!no.isTextual() || !FORMATO_COMPETENCIA.matcher(no.textValue()).matches()) {
            throw new ErroEstrutural("Campo 'periodo.competencia' fora do formato AAAA-MM: " + no);
        }
        try {
            return YearMonth.parse(no.textValue());
        } catch (DateTimeParseException e) {
            throw new ErroEstrutural("Campo 'periodo.competencia' fora do formato AAAA-MM: " + no, e);
        }
    }

    private static LocalDate lerData(JsonNode no, String campo) {
        if (no == null || no.isNull()) {
            throw new ErroEstrutural("Campo obrigatório ausente: " + campo);
        }
        if (!no.isTextual() || !FORMATO_DATA.matcher(no.textValue()).matches()) {
            throw new ErroEstrutural("Campo '" + campo + "' deve ser uma data AAAA-MM-DD: " + no);
        }
        try {
            return LocalDate.parse(no.textValue());
        } catch (DateTimeParseException e) {
            throw new ErroEstrutural("Campo '" + campo + "' não é uma data existente: " + no, e);
        }
    }
}
