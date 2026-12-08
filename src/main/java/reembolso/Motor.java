package reembolso;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/**
 * Orquestra as etapas na ordem da spec, seção 8 (DT-003). Não faz I/O (DT-002).
 *
 * <p>As etapas de recusa entram aqui, uma por task, na ordem das regras. As
 * etapas 7 (limites) e 8 (total) e a montagem final do resultado vêm nas tasks
 * seguintes.
 */
public final class Motor {

    private final PoliticaReembolso politica;
    private final Cambio cambio;
    private final List<Etapa> etapas;

    /**
     * O motor com a política v3 e as etapas, na ordem da seção 8. Transitório: até a T-031
     * (comando com {@code --politica}), esta é a política em uso quando nenhuma é informada.
     */
    public Motor() {
        this(Politica.v3());
    }

    /** O motor com a política lida do arquivo, sem arquivo de câmbio (só {@code BRL} é calculada). */
    public Motor(PoliticaReembolso politica) {
        this(politica, Cambio.vazio());
    }

    /** O motor com a política e o câmbio lidos dos arquivos e as etapas, na ordem da seção 8. */
    public Motor(PoliticaReembolso politica, Cambio cambio) {
        this(politica, cambio, List.of(
                new EtapaEstorno(),
                new EtapaCategoria(),
                new EtapaPeriodo(),
                new EtapaNotaFiscal(),
                new EtapaDuplicata(),
                new EtapaLimiteDiario(),
                new EtapaHospedagem()));
    }

    /** O motor com etapas escolhidas e a política v3, para os testes da ordem do pipeline. */
    Motor(List<Etapa> etapas) {
        this(Politica.v3(), etapas);
    }

    /** O motor com política e etapas escolhidas, sem arquivo de câmbio. */
    Motor(PoliticaReembolso politica, List<Etapa> etapas) {
        this(politica, Cambio.vazio(), etapas);
    }

    /** O motor com política, câmbio e etapas escolhidas. */
    Motor(PoliticaReembolso politica, Cambio cambio, List<Etapa> etapas) {
        this.politica = politica;
        this.cambio = cambio;
        this.etapas = List.copyOf(etapas);
    }

    /**
     * O cálculo completo, da árvore de entrada já lida ao resultado (spec, seção 8):
     * valida a estrutura (erro estrutural aborta com {@link ErroEstrutural}), valida os
     * itens (etapa 0), aplica as etapas e soma o total (RN-012). Não faz I/O (DT-002).
     *
     * @param raiz a árvore do JSON de entrada
     * @return o resultado, com um item por despesa, na ordem da entrada
     * @throws ErroEstrutural se a entrada tem erro estrutural (RN-001); nenhum resultado é produzido
     */
    public ResultadoCalculo calcular(JsonNode raiz) {
        Periodo periodo = ValidadorEntrada.validarEstrutura(raiz);
        String colaboradorId = ValidadorEntrada.lerColaboradorId(raiz);
        List<Item> itens = ValidadorEntrada.validarItens(raiz.get("despesas"));

        PoliticaReembolso.TabelaAplicavel tabela = politica.escolher(ValidadorEntrada.lerCentroCusto(raiz));
        Contexto contexto = avaliar(periodo, itens, tabela);

        List<ItemResultado> resultados = new ArrayList<>();
        for (int i = 0; i < itens.size(); i++) {
            Decisao decisao = contexto.decisao(i);
            if (decisao == null) {
                throw new IllegalStateException(
                        "O item " + itens.get(i).posicao() + " terminou sem decisão: toda despesa precisa de um motivo");
            }
            resultados.add(ItemResultado.de(contexto.itens().get(i), decisao));
        }
        return ResultadoCalculo.de(colaboradorId, periodo.competencia(), PoliticaAplicada.de(politica, tabela),
                resultados);
    }

    /**
     * Etapa 1 (RN-015): converte para reais o valor dos itens válidos em moeda estrangeira, com a taxa
     * da data (ou a mais recente anterior). O valor lançado é multiplicado pela taxa e arredondado uma
     * só vez (AMB-026). O item sem taxa fica sem valor considerado e sem taxa: o motor o recusa.
     */
    private List<Item> converter(List<Item> itens) {
        List<Item> convertidos = new ArrayList<>();
        for (Item item : itens) {
            if (!item.valido() || Cambio.BRL.equals(item.moeda())) {
                convertidos.add(item);
                continue;
            }
            convertidos.add(cambio.taxa(item.moeda(), item.data())
                    .map(taxa -> item.comConversao(taxa, Normalizacao.converter(item.valorLancado(), taxa)))
                    .orElse(item));
        }
        return convertidos;
    }

    /**
     * Aplica as etapas aos itens, na ordem. O item inválido é decidido primeiro
     * (etapa 0, RN-001) e não entra em nenhuma etapa. Depois, cada etapa só
     * decide o que ainda está em avaliação, então a primeira decisão vence.
     *
     * @return o contexto, com a decisão de cada item; um item ainda em avaliação
     *     não foi decidido por nenhuma das etapas aplicadas
     */
    public Contexto avaliar(Periodo periodo, List<Item> itens) {
        return avaliar(periodo, itens, politica.escolher(null));
    }

    /** Como {@link #avaliar(Periodo, List)}, com a tabela de limites já escolhida (RN-014). */
    public Contexto avaliar(Periodo periodo, List<Item> itens, PoliticaReembolso.TabelaAplicavel tabela) {
        Contexto contexto = new Contexto(periodo, converter(itens), politica, tabela);

        // Etapa 0 (RN-001): o item inválido é decidido primeiro.
        for (int i = 0; i < contexto.itens().size(); i++) {
            Item item = contexto.itens().get(i);
            if (!item.valido()) {
                contexto.decidir(i, Decisao.dadoInvalido(item.motivoInvalido()));
            }
        }

        // Etapa 1 (RN-015): o item que não pôde ser convertido é recusado aqui, antes de qualquer outra regra.
        for (int i = 0; i < contexto.itens().size(); i++) {
            Item item = contexto.itens().get(i);
            if (contexto.emAvaliacao(i) && item.valorConsiderado() == null) {
                contexto.decidir(i, Decisao.recusado(CodigoMotivo.TAXA_DE_CAMBIO_AUSENTE, "RN-015",
                        "Sem taxa de câmbio para " + item.moeda() + " em " + item.data() + " nem antes dessa data"));
            }
        }

        for (Etapa etapa : etapas) {
            etapa.aplicar(contexto);
        }
        return contexto;
    }
}
