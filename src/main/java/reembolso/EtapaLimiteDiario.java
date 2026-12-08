package reembolso;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Etapa 7 da spec (seção 8), RN-010: limite diário das categorias de periodicidade {@code dia}.
 *
 * <p>O limite é por categoria e por dia e vem da tabela aplicável (RN-014): na política padrão,
 * 60,00 para alimentação e 80,00 para transporte. Em dia de viagem (RN-009, {@link CoberturaViagem}),
 * alimentação e transporte recebem o acréscimo percentual da política (50%: 90,00 e 120,00 no padrão).
 * As demais categorias de periodicidade {@code dia}, como a representação, não recebem acréscimo
 * (AMB-020 e AMB-021). Os itens ainda em avaliação consomem o saldo do dia na ordem da entrada, e
 * cada um recebe {@code min(valor considerado, saldo)}. Item recusado ou ignorado
 * antes desta etapa não consome limite, porque só os itens em avaliação chegam aqui.
 *
 * <ul>
 *   <li>Aprovado igual ao considerado: {@code aprovado}, {@code DENTRO_DO_LIMITE}.
 *   <li>Aprovado menor que o considerado e maior que 0: {@code aprovado_parcial}, {@code LIMITE_DIARIO}.
 *   <li>Considerado maior que 0 e aprovado 0: {@code recusado}, {@code LIMITE_DIARIO_ESGOTADO}.
 *   <li>Considerado 0,00: sempre {@code aprovado}, mesmo com o saldo esgotado.
 * </ul>
 *
 * <p>Todo item decidido aqui sai com detalhes: o limite do dia e se o dia é de viagem (D-008).
 * A hospedagem não passa por esta etapa (RN-011).
 */
public final class EtapaLimiteDiario implements Etapa {

    private static final String REGRA = "RN-010";

    /** O saldo é por categoria e por dia. */
    private record Dia(String categoria, LocalDate data) {
    }

    @Override
    public void aplicar(Contexto contexto) {
        CoberturaViagem viagem = CoberturaViagem.de(contexto.itens(), contexto.tabela());
        Map<Dia, BigDecimal> saldos = new HashMap<>();

        for (int i = 0; i < contexto.itens().size(); i++) {
            if (!contexto.emAvaliacao(i)) {
                continue;
            }
            Item item = contexto.itens().get(i);
            PoliticaReembolso.Regra regra = contexto.regra(item.categoriaNormalizada());
            if (regra == null || regra.periodicidade() != PoliticaReembolso.Periodicidade.DIA) {
                continue;
            }

            boolean diaDeViagem = viagem.diaDeViagem(item.data());
            BigDecimal limite = diaDeViagem && recebeAcrescimo(item.categoriaNormalizada())
                    ? comAcrescimo(regra.limite(), contexto.politica().acrescimoEmViagemPercentual())
                    : comDuasCasas(regra.limite());
            Detalhes detalhes = new Detalhes.LimiteDiario(limite, diaDeViagem);

            Dia dia = new Dia(item.categoriaNormalizada(), item.data());
            BigDecimal saldo = saldos.getOrDefault(dia, limite);
            BigDecimal considerado = item.valorConsiderado();
            BigDecimal aprovado = considerado.min(saldo);
            saldos.put(dia, saldo.subtract(aprovado));

            contexto.decidir(i, decidir(item, considerado, aprovado, limite, detalhes));
        }
    }

    private static Decisao decidir(Item item, BigDecimal considerado, BigDecimal aprovado, BigDecimal limite,
            Detalhes detalhes) {
        String limiteTexto = Formato.dinheiro(limite);
        if (aprovado.compareTo(considerado) == 0) {
            return Decisao.aprovado(aprovado, CodigoMotivo.DENTRO_DO_LIMITE, REGRA,
                    "Valor dentro do limite diário de " + limiteTexto, detalhes);
        }
        if (aprovado.signum() > 0) {
            return Decisao.aprovadoParcial(aprovado, CodigoMotivo.LIMITE_DIARIO, REGRA,
                    "Excedente de " + Formato.dinheiro(considerado.subtract(aprovado))
                            + " cortado ao limite diário de " + limiteTexto,
                    detalhes);
        }
        return Decisao.recusado(CodigoMotivo.LIMITE_DIARIO_ESGOTADO, REGRA,
                "Limite diário de " + nomeDaCategoria(item.categoriaNormalizada()) + " já consumido", detalhes);
    }

    /** O acréscimo de viagem vale só para alimentação e transporte (AMB-009 e AMB-020). */
    private static boolean recebeAcrescimo(String categoriaNormalizada) {
        return Politica.CATEGORIA_ALIMENTACAO.equals(categoriaNormalizada)
                || Politica.CATEGORIA_TRANSPORTE.equals(categoriaNormalizada);
    }

    /** {@code limite × (100 + percentual) / 100}, em decimal exato, arredondado a 2 casas. */
    private static BigDecimal comAcrescimo(BigDecimal limite, BigDecimal percentual) {
        return limite.multiply(BigDecimal.valueOf(100).add(percentual))
                .divide(BigDecimal.valueOf(100), Normalizacao.CASAS_DECIMAIS, RoundingMode.HALF_UP);
    }

    /** O limite com no mínimo 2 casas, como o resto dos valores monetários. */
    private static BigDecimal comDuasCasas(BigDecimal limite) {
        return limite.scale() < Normalizacao.CASAS_DECIMAIS
                ? limite.setScale(Normalizacao.CASAS_DECIMAIS)
                : limite;
    }

    private static String nomeDaCategoria(String categoriaNormalizada) {
        return switch (categoriaNormalizada) {
            case Politica.CATEGORIA_ALIMENTACAO -> "alimentação";
            case Politica.CATEGORIA_TRANSPORTE -> "transporte";
            default -> categoriaNormalizada;
        };
    }
}
