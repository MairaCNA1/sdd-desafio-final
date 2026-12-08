package reembolso;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamWriteFeature;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.core.util.Separators;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BigIntegerNode;
import com.fasterxml.jackson.databind.node.DecimalNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Escreve o {@link ResultadoCalculo} como texto JSON (spec, seção 4; DT-005 e D-007).
 *
 * <ul>
 *   <li>Os números são números JSON, em notação simples (nunca {@code 1E+3}) e
 *       com os zeros finais preservados.</li>
 *   <li>{@code valor_considerado}, {@code valor_aprovado}, {@code total_reembolsavel}
 *       e {@code limite_aplicado} saem com 2 casas, em reais.</li>
 *   <li>{@code valor_lancado} sai com o valor original, na moeda da despesa, sem arredondar, e
 *       com no mínimo 2 casas. {@code taxa_aplicada} sai como foi lida, com no mínimo 2 casas.</li>
 *   <li>{@code politica_aplicada} traz a versão, a vigência, o centro de custo e a origem da tabela.</li>
 *   <li>Os campos ausentes saem como {@code null}. {@code detalhes} é omitido
 *       quando não há.</li>
 * </ul>
 *
 * Não faz I/O: devolve o texto, e quem grava o arquivo é {@link Main}.
 */
public final class SerializadorResultado {

    private static final int CASAS = Normalizacao.CASAS_DECIMAIS;

    private static final JsonNodeFactory FABRICA = JsonNodeFactory.instance;

    private static final ObjectMapper MAPEADOR = JsonMapper.builder()
            // Sem notação científica: 1000.00, e nunca 1E+3.
            .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
            .build();

    private static final DefaultPrettyPrinter IMPRESSORA = criarImpressora();

    private SerializadorResultado() {
    }

    private static DefaultPrettyPrinter criarImpressora() {
        DefaultIndenter indentacao = new DefaultIndenter("  ", "\n");
        Separators separadores = Separators.createDefaultInstance()
                .withObjectFieldValueSpacing(Separators.Spacing.AFTER)
                .withObjectEmptySeparator("")
                .withArrayEmptySeparator("");
        DefaultPrettyPrinter impressora = new DefaultPrettyPrinter().withSeparators(separadores);
        impressora.indentObjectsWith(indentacao);
        impressora.indentArraysWith(indentacao);
        return impressora;
    }

    /**
     * @throws ArithmeticException se um valor de 2 casas tiver mais casas
     *     (isso é erro de quem montou o resultado: o arredondamento é da RN-002)
     */
    public static String serializar(ResultadoCalculo resultado) {
        ObjectNode raiz = FABRICA.objectNode();
        raiz.put("colaborador_id", resultado.colaboradorId());
        raiz.put("competencia", resultado.competencia().toString());
        raiz.set("total_reembolsavel", dinheiro(resultado.totalReembolsavel()));
        raiz.set("politica_aplicada", politicaParaJson(resultado.politicaAplicada()));

        ArrayNode itens = raiz.putArray("itens");
        for (ItemResultado item : resultado.itens()) {
            itens.add(itemParaJson(item));
        }

        try {
            return MAPEADOR.writer(IMPRESSORA).writeValueAsString(raiz);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao escrever o resultado", e);
        }
    }

    private static ObjectNode politicaParaJson(PoliticaAplicada politica) {
        ObjectNode no = FABRICA.objectNode();
        no.put("versao", politica.versao());
        no.put("vigencia", politica.vigencia());
        no.put("centro_custo", politica.centroCusto());
        no.put("origem", politica.origem().texto());
        return no;
    }

    private static ObjectNode itemParaJson(ItemResultado item) {
        ObjectNode no = FABRICA.objectNode();
        no.put("posicao", item.posicao());
        no.put("id", item.id());
        no.put("categoria", item.categoria());
        no.set("valor_lancado", valorLancado(item.valorLancado()));
        no.put("moeda", item.moeda());
        no.set("taxa_aplicada", valorLancado(item.taxaAplicada()));
        no.set("valor_considerado", dinheiro(item.valorConsiderado()));
        no.set("valor_aprovado", dinheiro(item.valorAprovado()));
        no.put("status", item.status().codigo());

        ObjectNode motivo = no.putObject("motivo");
        motivo.put("codigo", item.motivo().codigo().name());
        motivo.put("regra", item.motivo().regra());
        motivo.put("mensagem", item.motivo().mensagem());

        if (item.detalhes() != null) {
            no.set("detalhes", detalhesParaJson(item.detalhes()));
        }
        return no;
    }

    private static ObjectNode detalhesParaJson(Detalhes detalhes) {
        ObjectNode no = FABRICA.objectNode();
        switch (detalhes) {
            case Detalhes.LimiteDiario d -> {
                no.set("limite_aplicado", dinheiro(d.limiteAplicado()));
                no.put("dia_de_viagem", d.diaDeViagem());
            }
            case Detalhes.LimiteHospedagem h -> {
                no.set("limite_aplicado", dinheiro(h.limiteAplicado()));
                no.set("diarias_consideradas", BigIntegerNode.valueOf(h.diariasConsideradas()));
            }
        }
        return no;
    }

    /** Valor com exatamente 2 casas. Nulo vira {@code null}. */
    private static JsonNode dinheiro(BigDecimal valor) {
        if (valor == null) {
            return FABRICA.nullNode();
        }
        return DecimalNode.valueOf(valor.setScale(CASAS, RoundingMode.UNNECESSARY));
    }

    /** Valor original (ou taxa), completado com zeros até 2 casas, sem arredondar (D-007). */
    private static JsonNode valorLancado(BigDecimal valor) {
        if (valor == null) {
            return FABRICA.nullNode();
        }
        BigDecimal escrito = valor.scale() < CASAS ? valor.setScale(CASAS) : valor;
        return DecimalNode.valueOf(escrito);
    }
}
