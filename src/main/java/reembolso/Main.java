package reembolso;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.InvalidPathException;

/**
 * Ponto de entrada da linha de comando. É a única classe que toca arquivos e o
 * console (plan.md, seção 2): lê a entrada, chama o {@link Motor} e grava o resultado.
 *
 * <p>Códigos de saída: 0 em sucesso, 1 em erro de entrada (erro estrutural,
 * arquivo ilegível ou inexistente, ou falha ao gravar) e 2 em uso inválido da
 * linha de comando. Em erro, a mensagem vai para {@code stderr} e o arquivo de
 * saída não é criado nem alterado (DT-008). Toda leitura e gravação é em UTF-8
 * (DT-011), seja qual for a codificação padrão do ambiente.
 */
public final class Main {

    static final int SAIDA_OK = 0;
    static final int SAIDA_ERRO_DE_ENTRADA = 1;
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
        if (args.length >= 1 && "calcular".equals(args[0])) {
            return calcular(args, saida, erro);
        }
        erro.println("Uso inválido. Execute com --help para ver os comandos.");
        return SAIDA_USO_INVALIDO;
    }

    private static int calcular(String[] args, PrintStream saida, PrintStream erro) {
        String entrada = null;
        String destino = null;
        for (int i = 1; i < args.length; i++) {
            boolean temValor = i + 1 < args.length;
            if ("--input".equals(args[i]) && temValor && entrada == null) {
                entrada = args[++i];
            } else if ("--output".equals(args[i]) && temValor && destino == null) {
                destino = args[++i];
            } else {
                erro.println("Uso inválido do comando calcular: argumento inesperado ou sem valor: " + args[i]);
                erro.println("Uso: calcular --input <arquivo> --output <arquivo>");
                return SAIDA_USO_INVALIDO;
            }
        }
        if (entrada == null || destino == null) {
            erro.println("Uso inválido do comando calcular: --input e --output são obrigatórios.");
            erro.println("Uso: calcular --input <arquivo> --output <arquivo>");
            return SAIDA_USO_INVALIDO;
        }

        try {
            String json = lerEmUtf8(Path.of(entrada));
            ResultadoCalculo resultado = new Motor().calcular(LeitorJson.ler(json));
            String texto = SerializadorResultado.serializar(resultado) + "\n";
            // O arquivo só é tocado depois de o resultado inteiro estar pronto (DT-008).
            Files.writeString(Path.of(destino), texto, StandardCharsets.UTF_8);
            saida.println("Resultado gravado em " + destino);
            return SAIDA_OK;
        } catch (ErroEstrutural e) {
            erro.println("Erro na entrada: " + e.getMessage());
            return SAIDA_ERRO_DE_ENTRADA;
        } catch (IOException | InvalidPathException e) {
            erro.println("Falha ao ler ou gravar arquivo: " + e);
            return SAIDA_ERRO_DE_ENTRADA;
        }
    }

    /**
     * Lê o arquivo como UTF-8 estrito: bytes que não formam UTF-8 válido tornam o
     * arquivo ilegível (RN-001), em vez de virarem caracteres trocados.
     */
    private static String lerEmUtf8(Path caminho) throws IOException {
        byte[] bytes = Files.readAllBytes(caminho);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new ErroEstrutural("Arquivo ilegível: o conteúdo não é UTF-8 válido", e);
        }
    }

    static String textoAjuda() {
        return """
                Motor de cálculo de reembolso de despesas corporativas.

                Uso:
                  java -jar reembolso.jar calcular --input <arquivo> --output <arquivo>
                  java -jar reembolso.jar --help

                Comandos:
                  calcular   Lê um JSON de despesas e grava o JSON com a decisão de cada item e o total.

                Códigos de saída:
                  0  resultado gravado
                  1  erro na entrada (estrutura inválida, arquivo ilegível ou inexistente); nada é gravado
                  2  uso inválido da linha de comando
                """;
    }
}
