package reembolso;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Etapa 7 da spec (seção 8), RN-010: limite diário de alimentação e transporte.
 *
 * <p>O limite é por categoria e por dia: 60,00 para alimentação e 80,00 para
 * transporte, e 90,00 e 120,00 em dia de viagem (RN-009, {@link CoberturaViagem}).
 * Os itens ainda em avaliação consomem o saldo do dia na ordem da entrada, e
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
        CoberturaViagem viagem = CoberturaViagem.de(contexto.itens());
        Map<Dia, BigDecimal> saldos = new HashMap<>();

        for (int i = 0; i < contexto.itens().size(); i++) {
            if (!contexto.emAvaliacao(i)) {
                continue;
            }
            Item item = contexto.itens().get(i);
            BigDecimal limiteBase = limiteBase(item.categoriaNormalizada());
            if (limiteBase == null) {
                continue;
            }

            boolean diaDeViagem = viagem.diaDeViagem(item.data());
            BigDecimal limite = diaDeViagem
                    ? limiteBase.multiply(Politica.FATOR_DIA_DE_VIAGEM).setScale(Normalizacao.CASAS_DECIMAIS,
                            RoundingMode.HALF_UP)
                    : limiteBase;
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

    private static BigDecimal limiteBase(String categoriaNormalizada) {
        return switch (categoriaNormalizada) {
            case Politica.CATEGORIA_ALIMENTACAO -> Politica.LIMITE_DIARIO_ALIMENTACAO;
            case Politica.CATEGORIA_TRANSPORTE -> Politica.LIMITE_DIARIO_TRANSPORTE;
            default -> null;
        };
    }

    private static String nomeDaCategoria(String categoriaNormalizada) {
        return Politica.CATEGORIA_ALIMENTACAO.equals(categoriaNormalizada) ? "alimentação" : "transporte";
    }
}
