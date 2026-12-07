package reembolso;

/**
 * Uma etapa do pipeline (spec, seção 8). Cada etapa só decide itens que ainda
 * estão em avaliação, então a ordem das etapas define o motivo de um item que
 * falha em mais de uma regra: vale o da primeira (DT-003).
 */
@FunctionalInterface
public interface Etapa {

    void aplicar(Contexto contexto);
}
