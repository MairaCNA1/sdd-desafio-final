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

    private final List<Etapa> etapas;

    /** O motor com as etapas da política, na ordem da seção 8. */
    public Motor() {
        this(List.of(
                new EtapaEstorno(),
                new EtapaCategoria(),
                new EtapaPeriodo(),
                new EtapaNotaFiscal(),
                new EtapaDuplicata(),
                new EtapaLimiteDiario(),
                new EtapaHospedagem()));
    }

    /** O motor com etapas escolhidas, para os testes da ordem do pipeline. */
    Motor(List<Etapa> etapas) {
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

        Contexto contexto = avaliar(periodo, itens);

        List<ItemResultado> resultados = new ArrayList<>();
        for (int i = 0; i < itens.size(); i++) {
            Decisao decisao = contexto.decisao(i);
            if (decisao == null) {
                throw new IllegalStateException(
                        "O item " + itens.get(i).posicao() + " terminou sem decisão: toda despesa precisa de um motivo");
            }
            resultados.add(ItemResultado.de(itens.get(i), decisao));
        }
        return ResultadoCalculo.de(colaboradorId, periodo.competencia(), resultados);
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
        Contexto contexto = new Contexto(periodo, itens);

        for (int i = 0; i < itens.size(); i++) {
            Item item = itens.get(i);
            if (!item.valido()) {
                contexto.decidir(i, Decisao.dadoInvalido(item.motivoInvalido()));
            }
        }

        for (Etapa etapa : etapas) {
            etapa.aplicar(contexto);
        }
        return contexto;
    }
}
