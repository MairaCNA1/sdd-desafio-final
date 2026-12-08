package reembolso;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * RN-009, AMB-009, DT-007: os dias de viagem, isto é, os dias cobertos por uma
 * despesa de hospedagem.
 *
 * <p>A cobertura vai da data da hospedagem por N dias consecutivos, contando a
 * própria data (N vem da RN-011, {@link LeitorDiarias}). Conta qualquer
 * hospedagem de categoria que conste na tabela aplicável (RN-014), inclusive com
 * limite 0,00, mesmo se for recusada: por {@code FORA_DO_PERIODO}, por
 * {@code CATEGORIA_FORA_DA_POLITICA} (limite 0,00) ou por falta de taxa de câmbio. Não contam
 * hospedagem {@code DADO_INVALIDO}, hospedagem que a tabela aplicável não lista (o
 * {@code CC-ADM}, por exemplo) nem estorno de hospedagem (valor considerado negativo).
 * Valor zero conta.
 *
 * <p>Guarda um intervalo por hospedagem, nunca os dias um a um (DT-007), e o
 * fim do intervalo é limitado ao maior dia que o calendário aceita. Assim um N
 * enorme não trava nem estoura. O resultado não depende do status que a
 * hospedagem recebe nas etapas de recusa: é calculado a partir dos itens.
 */
public final class CoberturaViagem {

    private record Intervalo(LocalDate inicio, LocalDate fim) {
        boolean contem(LocalDate dia) {
            return !dia.isBefore(inicio) && !dia.isAfter(fim);
        }
    }

    private final List<Intervalo> intervalos;

    private CoberturaViagem(List<Intervalo> intervalos) {
        this.intervalos = List.copyOf(intervalos);
    }

    /**
     * A cobertura das hospedagens entre os itens, na ordem da entrada, com a tabela de limites
     * aplicável: só conta a hospedagem se a tabela lista a categoria (RN-009, AMB-019).
     */
    public static CoberturaViagem de(List<Item> itens, PoliticaReembolso.TabelaAplicavel tabela) {
        boolean tabelaListaHospedagem = tabela.regra(Politica.CATEGORIA_HOSPEDAGEM) != null;
        List<Intervalo> intervalos = new ArrayList<>();
        for (Item item : itens) {
            if (tabelaListaHospedagem && cobre(item)) {
                intervalos.add(intervaloDe(item));
            }
        }
        return new CoberturaViagem(intervalos);
    }

    /** A cobertura com a tabela padrão da política v3 (transitório, até a T-031). */
    public static CoberturaViagem de(List<Item> itens) {
        return de(itens, Politica.v3().escolher(null));
    }

    /** O dia é de viagem se algum intervalo de hospedagem o cobre. */
    public boolean diaDeViagem(LocalDate dia) {
        for (Intervalo intervalo : intervalos) {
            if (intervalo.contem(dia)) {
                return true;
            }
        }
        return false;
    }

    private static boolean cobre(Item item) {
        return item.valido()
                && Politica.CATEGORIA_HOSPEDAGEM.equals(item.categoriaNormalizada())
                && sinal(item) >= 0;
    }

    /**
     * O sinal do valor em reais. A hospedagem sem taxa de câmbio não tem valor considerado, e o sinal
     * do valor lançado vale (a taxa é sempre positiva): ela ainda cobre os dias, como a recusada por
     * outro motivo (RN-009).
     */
    private static int sinal(Item item) {
        return (item.valorConsiderado() != null ? item.valorConsiderado() : item.valorLancado()).signum();
    }

    private static Intervalo intervaloDe(Item item) {
        BigInteger diasAlemDaData = LeitorDiarias.ler(item.descricao()).subtract(BigInteger.ONE);
        long diasAteOFimDoCalendario = ChronoUnit.DAYS.between(item.data(), LocalDate.MAX);
        LocalDate fim = diasAlemDaData.compareTo(BigInteger.valueOf(diasAteOFimDoCalendario)) >= 0
                ? LocalDate.MAX
                : item.data().plusDays(diasAlemDaData.longValueExact());
        return new Intervalo(item.data(), fim);
    }
}
