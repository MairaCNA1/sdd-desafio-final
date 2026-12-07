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
 * hospedagem de categoria reconhecida, mesmo se for recusada, inclusive por
 * {@code FORA_DO_PERIODO}. Não contam hospedagem {@code DADO_INVALIDO} nem
 * estorno de hospedagem (valor considerado negativo). Valor zero conta.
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

    /** A cobertura das hospedagens entre os itens, na ordem da entrada. */
    public static CoberturaViagem de(List<Item> itens) {
        List<Intervalo> intervalos = new ArrayList<>();
        for (Item item : itens) {
            if (cobre(item)) {
                intervalos.add(intervaloDe(item));
            }
        }
        return new CoberturaViagem(intervalos);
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
                && item.valorConsiderado().signum() >= 0;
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
