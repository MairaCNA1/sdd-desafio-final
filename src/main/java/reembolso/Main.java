package reembolso;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Ponto de entrada da linha de comando. É a única classe que toca o console
 * (plan.md, seção 2). Nesta etapa (T-001) só existe a ajuda; o subcomando
 * {@code calcular} é implementado na T-019.
 */
public final class Main {

    static final int SAIDA_OK = 0;
    static final int SAIDA_USO_INVALIDO = 2;

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream saida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream erro = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        int codigo = executar(args, saida, erro);
        System.exit(codigo);
    }

    /** Interpreta os argumentos e devolve o código de saída. Não encerra a JVM. */
    static int executar(String[] args, PrintStream saida, PrintStream erro) {
        if (args.length == 1 && ("--help".equals(args[0]) || "-h".equals(args[0]))) {
            saida.print(textoAjuda());
            return SAIDA_OK;
        }
        erro.println("Uso inválido. Execute com --help para ver os comandos.");
        return SAIDA_USO_INVALIDO;
    }

    static String textoAjuda() {
        return """
                Motor de cálculo de reembolso de despesas corporativas.

                Uso:
                  java -jar reembolso.jar calcular --input <arquivo> --output <arquivo>
                  java -jar reembolso.jar --help

                Comandos:
                  calcular   Lê um JSON de despesas e grava o JSON com a decisão de cada item e o total.
                """;
    }
}
