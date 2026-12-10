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
import java.util.function.Function;

/**
 * Ponto de entrada da linha de comando. É a única classe que toca arquivos e o
 * console (plan.md, seção 2): lê a entrada, a política e, se informado, o câmbio, chama o
 * {@link Motor} e grava o resultado.
 *
 * <p>Códigos de saída: 0 em sucesso, 1 em erro de entrada (erro estrutural na entrada, na política
 * ou no câmbio, arquivo ilegível ou inexistente, ou falha ao gravar) e 2 em uso inválido da
 * linha de comando (por exemplo, {@code --politica} ausente). Em erro, a mensagem vai para
 * {@code stderr} e o arquivo de saída não é criado nem alterado (DT-008, DT-014). Toda leitura e gravação é em UTF-8
 * (DT-011), seja qual for a codificação padrão do ambiente.
 */
public final class Main {

    static final int SAIDA_OK = 0;
    static final int SAIDA_ERRO_DE_ENTRADA = 1;
    static final int SAIDA_USO_INVALIDO = 2;

    private static final String USO_CALCULAR =
            "Uso: calcular --input <arquivo> --politica <arquivo> [--cambio <arquivo>] --output <arquivo>";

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
        String arquivoPolitica = null;
        String arquivoCambio = null;
        for (int i = 1; i < args.length; i++) {
            boolean temValor = i + 1 < args.length;
            if ("--input".equals(args[i]) && temValor && entrada == null) {
                entrada = args[++i];
            } else if ("--output".equals(args[i]) && temValor && destino == null) {
                destino = args[++i];
            } else if ("--politica".equals(args[i]) && temValor && arquivoPolitica == null) {
                arquivoPolitica = args[++i];
            } else if ("--cambio".equals(args[i]) && temValor && arquivoCambio == null) {
                arquivoCambio = args[++i];
            } else {
                erro.println("Uso inválido do comando calcular: argumento inesperado ou sem valor: " + args[i]);
                erro.println(USO_CALCULAR);
                return SAIDA_USO_INVALIDO;
            }
        }
        if (entrada == null || destino == null || arquivoPolitica == null) {
            erro.println("Uso inválido do comando calcular: --input, --politica e --output são obrigatórios.");
            erro.println(USO_CALCULAR);
            return SAIDA_USO_INVALIDO;
        }

        try {
            // Tudo é lido e validado antes de qualquer gravação: um arquivo inválido não toca a saída (DT-008).
            PoliticaReembolso politica = carregar("Arquivo de política", arquivoPolitica, LeitorPolitica::ler);
            Cambio cambio = arquivoCambio == null
                    ? Cambio.vazio()
                    : carregar("Arquivo de câmbio", arquivoCambio, LeitorCambio::ler);
            String json = lerEmUtf8(Path.of(entrada));
            ResultadoCalculo resultado = new Motor(politica, cambio).calcular(LeitorJson.ler(json));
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
     * Lê e valida um arquivo de apoio (política ou câmbio). Qualquer problema, inclusive arquivo
     * inexistente, ilegível ou que não é UTF-8, é erro estrutural da execução (RN-014, RN-015), e a
     * mensagem diz qual arquivo é.
     */
    private static <T> T carregar(String rotulo, String caminho, Function<String, T> leitor) {
        try {
            return leitor.apply(lerEmUtf8(Path.of(caminho)));
        } catch (ErroEstrutural e) {
            throw new ErroEstrutural(rotulo + " " + caminho + ": " + e.getMessage(), e);
        } catch (IOException | InvalidPathException e) {
            throw new ErroEstrutural(rotulo + " " + caminho + ": não foi possível ler (" + e + ")", e);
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
                  java -jar reembolso.jar calcular --input <arquivo> --politica <arquivo> [--cambio <arquivo>] --output <arquivo>
                  java -jar reembolso.jar --help

                Comandos:
                  calcular   Lê um JSON de despesas e grava o JSON com a decisão de cada item e o total.

                Argumentos de calcular:
                  --input     arquivo JSON com as despesas do colaborador (obrigatório)
                  --politica  arquivo JSON com a política de reembolso: limites por centro de custo (obrigatório)
                  --cambio    arquivo JSON com as taxas de câmbio, para despesas em outra moeda (opcional;
                              sem ele, só despesas em BRL são calculadas)
                  --output    arquivo JSON do resultado (obrigatório)

                Códigos de saída:
                  0  resultado gravado
                  1  erro na entrada, na política ou no câmbio (estrutura inválida, arquivo ilegível ou
                     inexistente); nada é gravado
                  2  uso inválido da linha de comando (por exemplo, --politica ausente)
                """;
    }
}
