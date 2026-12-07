package reembolso;

import java.math.BigInteger;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RN-011 (leitura de N), AMB-003, DT-006: lê da descrição a quantidade de
 * diárias de uma hospedagem.
 *
 * <p>Vale somente a primeira ocorrência de um número inteiro, em algarismos,
 * seguido (com espaços opcionais) de "diária(s)" ou "noite(s)", sem diferenciar
 * maiúsculas e acentos. Se esse número for 0, ou se não houver ocorrência, N = 1.
 * Nenhuma outra ocorrência é considerada. Um número que faz parte de um decimal
 * (1,5 ou 1.5) não é inteiro e não conta. Números por extenso não são lidos.
 *
 * <p>N é um inteiro sem limite ({@link BigInteger}): um número enorme não estoura.
 */
public final class LeitorDiarias {

    /** Quando não há número, ou ele é 0. */
    private static final BigInteger UMA = BigInteger.ONE;

    private static final Pattern OCORRENCIA =
            Pattern.compile("(?<![\\d.,])(\\d+)\\s*(?:diarias?|noites?)\\b");

    private LeitorDiarias() {
    }

    /** O N da descrição, sempre maior ou igual a 1. */
    public static BigInteger ler(String descricao) {
        Matcher achou = OCORRENCIA.matcher(semAcentoEmMinusculas(descricao));
        if (!achou.find()) {
            return UMA;
        }
        BigInteger n = new BigInteger(achou.group(1));
        return n.signum() == 0 ? UMA : n;
    }

    private static String semAcentoEmMinusculas(String texto) {
        String decomposto = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return decomposto.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
