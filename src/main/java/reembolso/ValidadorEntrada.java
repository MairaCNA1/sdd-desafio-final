package reembolso;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Etapa 0 da spec (seção 8): validação da entrada (RN-001).
 * {@link #validarEstrutura} trata os erros estruturais, que abortam tudo (T-003).
 * {@link #validarItens} trata os erros de item, que recusam só o item (T-004).
 */
public final class ValidadorEntrada {

    private static final Pattern FORMATO_COMPETENCIA = Pattern.compile("\\d{4}-\\d{2}");
    private static final Pattern FORMATO_MOEDA = Pattern.compile("[A-Za-z]{3}");
    private static final Pattern FORMATO_DATA =Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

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

    /**
     * Lê o {@code colaborador_id} da entrada (spec, seção 4 e RN-001). O
     * colaborador só informa; nada aqui aborta. Devolve nulo quando
     * {@code colaborador} está ausente ou não é um objeto, ou quando o
     * {@code id} dele está ausente ou não é texto. Um {@code id} em texto vazio
     * é copiado como está.
     */
    public static String lerColaboradorId(JsonNode raiz) {
        if (raiz == null || !raiz.isObject()) {
            return null;
        }
        JsonNode colaborador = raiz.get("colaborador");
        if (colaborador == null || !colaborador.isObject()) {
            return null;
        }
        JsonNode id = colaborador.get("id");
        return id != null && id.isTextual() ? id.textValue() : null;
    }

    /**
     * O {@code colaborador.centro_custo} da entrada, ou nulo se não existe. Não valida o tipo:
     * centro ausente, nulo, vazio ou que não é texto vale a política padrão (RN-014), então
     * quem escolhe a tabela decide ({@link PoliticaReembolso#escolher}).
     */
    public static JsonNode lerCentroCusto(JsonNode raiz) {
        if (raiz == null || !raiz.isObject()) {
            return null;
        }
        JsonNode colaborador = raiz.get("colaborador");
        if (colaborador == null || !colaborador.isObject()) {
            return null;
        }
        return colaborador.get("centro_custo");
    }

    // ---- Erros de item (T-004) ----

    /**
     * Valida cada despesa da lista e devolve um item por elemento, na ordem da
     * entrada. Um item com erro não derruba os demais: ele sai marcado como
     * inválido ({@link Item#valido()} falso), com a mensagem do primeiro campo
     * que falhou. Uma lista vazia gera uma lista vazia.
     *
     * <p>Os campos são avaliados na ordem da spec (seção 4): {@code id},
     * {@code data}, {@code categoria}, {@code descricao}, {@code fornecedor},
     * {@code valor} e {@code tem_nota_fiscal}. A mensagem cita o primeiro que falhou.
     *
     * @param despesas o nó {@code despesas}, já aprovado por {@link #validarEstrutura}
     * @throws ErroEstrutural se {@code despesas} não for uma lista
     */
    public static List<Item> validarItens(JsonNode despesas) {
        if (despesas == null || !despesas.isArray()) {
            throw new ErroEstrutural("Campo 'despesas' deve ser uma lista");
        }
        List<Item> itens = new ArrayList<>();
        int posicao = 1;
        for (JsonNode elemento : despesas) {
            itens.add(validarItem(posicao, elemento));
            posicao++;
        }
        return itens;
    }

    private static Item validarItem(int posicao, JsonNode elemento) {
        // Elemento que não é um objeto: item inválido com todos os campos nulos.
        if (elemento == null || !elemento.isObject()) {
            return new Item(posicao, null, null, null, null, "", null, null, null, null, null, false,
                    "Item inválido: o elemento da lista de despesas não é um objeto");
        }

        Falhas falhas = new Falhas();

        // id: obrigatório; texto vazio também é inválido.
        String id = lerTexto(elemento.get("id"), "id", true, falhas);

        // data: obrigatória, uma data de calendário existente no formato AAAA-MM-DD.
        LocalDate data = lerDataDoItem(elemento.get("data"), falhas);

        // categoria: obrigatória e texto. Vazia não invalida o item: não é reconhecida (RN-005).
        String categoria = lerTexto(elemento.get("categoria"), "categoria", false, falhas);

        // descricao e fornecedor: opcionais. Ausente ou vazio equivale a ausente. null ou não texto invalida.
        String descricao = lerTextoOpcional(elemento.get("descricao"), "descricao", falhas);
        String fornecedor = lerTextoOpcional(elemento.get("fornecedor"), "fornecedor", falhas);

        // valor: obrigatório e número. Texto e verdadeiro/falso não são números.
        BigDecimal valorLancado = lerValor(elemento.get("valor"), falhas);

        // moeda: opcional. Ausente ou vazia vale BRL. Não texto, ou sem três letras, invalida (RN-015, AMB-023).
        String moeda = lerMoeda(elemento.get("moeda"), falhas);

        // BRL não se converte: o valor considerado é o lançado arredondado e a taxa é 1,00. Moeda estrangeira
        // fica sem valor considerado e sem taxa até o motor converter (RN-015): é ele quem tem o câmbio.
        boolean emReais = Cambio.BRL.equals(moeda);
        BigDecimal valorConsiderado = valorLancado == null || !emReais ? null : Normalizacao.arredondar(valorLancado);
        // Data ausente ou inválida deixa a taxa nula, também para BRL (AMB-030).
        BigDecimal taxaAplicada = emReais && data != null ? Cambio.TAXA_BRL : null;

        // tem_nota_fiscal: opcional (ausente = falso). null ou diferente de verdadeiro/falso invalida.
        boolean temNotaFiscal = lerNotaFiscal(elemento.get("tem_nota_fiscal"), falhas);

        String categoriaNormalizada = categoria == null ? null : Normalizacao.normalizarCategoria(categoria);

        return new Item(posicao, id, categoria, categoriaNormalizada, data, descricao == null ? "" : descricao,
                fornecedor, valorLancado, valorConsiderado, moeda, taxaAplicada, temNotaFiscal, falhas.primeira);
    }

    /** Texto obrigatório. Devolve nulo, e registra a falha, se ausente, nulo ou não texto. */
    private static String lerTexto(JsonNode no, String campo, boolean vazioInvalida, Falhas falhas) {
        if (no == null) {
            falhas.registrar("Campo obrigatório ausente: " + campo);
            return null;
        }
        if (!no.isTextual()) {
            falhas.registrar("Campo inválido: " + campo + " deve ser texto");
            return null;
        }
        if (vazioInvalida && no.textValue().isBlank()) {
            falhas.registrar("Campo inválido: " + campo + " está vazio");
            return null;
        }
        return no.textValue();
    }

    /** Texto opcional. Ausente ou vazio vira nulo. Nulo explícito ou não texto registra falha. */
    private static String lerTextoOpcional(JsonNode no, String campo, Falhas falhas) {
        if (no == null) {
            return null;
        }
        if (!no.isTextual()) {
            falhas.registrar("Campo inválido: " + campo + " deve ser texto");
            return null;
        }
        return no.textValue().isBlank() ? null : no.textValue();
    }

    private static LocalDate lerDataDoItem(JsonNode no, Falhas falhas) {
        if (no == null) {
            falhas.registrar("Campo obrigatório ausente: data");
            return null;
        }
        if (no.isTextual() && FORMATO_DATA.matcher(no.textValue()).matches()) {
            try {
                return LocalDate.parse(no.textValue());
            } catch (DateTimeParseException e) {
                // cai na falha abaixo: o formato é de data, mas o dia não existe
            }
        }
        falhas.registrar("Campo inválido: data deve ser uma data existente no formato AAAA-MM-DD");
        return null;
    }

    private static BigDecimal lerValor(JsonNode no, Falhas falhas) {
        if (no == null) {
            falhas.registrar("Campo obrigatório ausente: valor");
            return null;
        }
        if (!no.isNumber()) {
            falhas.registrar("Campo inválido: valor deve ser um número");
            return null;
        }
        return no.decimalValue();
    }

    /**
     * Moeda opcional (RN-015). Ausente ou vazia vale {@code BRL}. O código ignora maiúsculas e espaços
     * nas pontas e sai em maiúsculas. Não texto (inclusive nulo explícito), ou sem exatamente três
     * letras, registra a falha e devolve nulo. Não confere o código contra a lista ISO (AMB-023).
     */
    private static String lerMoeda(JsonNode no, Falhas falhas) {
        if (no == null) {
            return Cambio.BRL;
        }
        if (!no.isTextual()) {
            falhas.registrar("Campo inválido: moeda deve ser texto");
            return null;
        }
        String codigo = no.textValue().strip();
        if (codigo.isEmpty()) {
            return Cambio.BRL;
        }
        if (!FORMATO_MOEDA.matcher(codigo).matches()) {
            falhas.registrar("Campo inválido: moeda deve ter exatamente três letras (código ISO 4217)");
            return null;
        }
        return codigo.toUpperCase(Locale.ROOT);
    }

    private static boolean lerNotaFiscal(JsonNode no, Falhas falhas) {
        if (no == null) {
            return false;
        }
        if (!no.isBoolean()) {
            falhas.registrar("Campo inválido: tem_nota_fiscal deve ser verdadeiro ou falso");
            return false;
        }
        return no.booleanValue();
    }

    /** Guarda a primeira falha encontrada no item. */
    private static final class Falhas {
        private String primeira;

        void registrar(String mensagem) {
            if (primeira == null) {
                primeira = mensagem;
            }
        }
    }
}
