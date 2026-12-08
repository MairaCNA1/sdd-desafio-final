package reembolso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Etapa 6 da spec (seção 8), RN-008: são duplicatas as despesas de mesma data,
 * mesma categoria, mesmo fornecedor (ignorando maiúsculas e espaços nas pontas),
 * mesma moeda e mesmo valor considerado (em reais). A descrição e o {@code id} não contam.
 *
 * <p>A comparação é feita só entre despesas elegíveis, isto é, as que ainda
 * estão em avaliação depois das etapas 2 a 5 (D-002). A primeira, na ordem da
 * entrada, é mantida. As seguintes são recusadas com {@code DUPLICATA}, e a
 * mensagem cita o {@code id} da mantida. Uma despesa sem fornecedor (ausente ou
 * vazio) não participa: nunca é duplicata nem torna outra duplicata.
 */
public final class EtapaDuplicata implements Etapa {

    /** O que torna duas despesas iguais. */
    private record Chave(LocalDate data, String categoria, String fornecedor, String moeda,
            BigDecimal valorConsiderado) {
    }

    @Override
    public void aplicar(Contexto contexto) {
        Map<Chave, Item> mantidas = new HashMap<>();

        for (int i = 0; i < contexto.itens().size(); i++) {
            if (!contexto.emAvaliacao(i)) {
                continue;
            }
            Item item = contexto.itens().get(i);
            if (item.fornecedor() == null) {
                continue;
            }

            Chave chave = new Chave(
                    item.data(),
                    item.categoriaNormalizada(),
                    Normalizacao.normalizarFornecedor(item.fornecedor()),
                    item.moeda(),
                    item.valorConsiderado());

            Item mantida = mantidas.putIfAbsent(chave, item);
            if (mantida != null) {
                contexto.decidir(i, Decisao.recusado(CodigoMotivo.DUPLICATA, "RN-008",
                        "Duplicata da despesa " + mantida.id()
                                + " (mesma data, categoria, fornecedor e valor)"));
            }
        }
    }
}
