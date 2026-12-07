package reembolso;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Etapa 7 da spec (seção 8), RN-011: teto de hospedagem.
 *
 * <p>N é lido da descrição ({@link LeitorDiarias}), e o teto é N × 250,00. Cada
 * despesa é avaliada isoladamente: duas hospedagens na mesma data têm, cada uma,
 * o seu teto, e a ampliação de viagem (RN-009) não se aplica. O pago é
 * {@code min(valor considerado, teto)}.
 *
 * <ul>
 *   <li>Sem corte: {@code aprovado}, {@code DENTRO_DO_LIMITE}.
 *   <li>Com corte: {@code aprovado_parcial}, {@code LIMITE_HOSPEDAGEM}.
 * </ul>
 *
 * <p>Só decide itens em avaliação, então a hospedagem recusada antes não chega
 * aqui. Todo item decidido sai com detalhes: o teto e o N (D-008). N é um
 * inteiro sem limite, e a conta do teto é em decimal exato, então um número
 * enorme de diárias não estoura.
 */
public final class EtapaHospedagem extends EtapaPorItem {

    private static final String REGRA = "RN-011";

    @Override
    protected Decisao avaliar(Item item, Contexto contexto) {
        if (!Politica.CATEGORIA_HOSPEDAGEM.equals(item.categoriaNormalizada())) {
            return null;
        }

        BigInteger diarias = LeitorDiarias.ler(item.descricao());
        BigDecimal teto = Politica.TETO_HOSPEDAGEM_POR_DIARIA.multiply(new BigDecimal(diarias));
        Detalhes detalhes = new Detalhes.LimiteHospedagem(teto, diarias);

        BigDecimal considerado = item.valorConsiderado();
        BigDecimal aprovado = considerado.min(teto);
        String tetoTexto = "teto de hospedagem de " + Formato.dinheiro(teto) + " (" + diariasTexto(diarias) + ")";

        if (aprovado.compareTo(considerado) == 0) {
            return Decisao.aprovado(aprovado, CodigoMotivo.DENTRO_DO_LIMITE, REGRA,
                    "Valor dentro do " + tetoTexto, detalhes);
        }
        return Decisao.aprovadoParcial(aprovado, CodigoMotivo.LIMITE_HOSPEDAGEM, REGRA,
                "Excedente de " + Formato.dinheiro(considerado.subtract(aprovado)) + " cortado ao " + tetoTexto,
                detalhes);
    }

    private static String diariasTexto(BigInteger diarias) {
        return diarias + (diarias.equals(BigInteger.ONE) ? " diária" : " diárias");
    }
}
