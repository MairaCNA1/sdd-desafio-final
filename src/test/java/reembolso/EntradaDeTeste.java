package reembolso;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Montagem de entradas para os testes das regras. Só monta dados: nenhum
 * resultado esperado vem daqui. Os esperados vêm da spec e do exemplo oficial.
 */
final class EntradaDeTeste {

    /** O período do exemplo oficial: competência 2026-07, de 01/07 a 31/07. */
    static final Periodo JULHO =
            new Periodo(YearMonth.of(2026, 7), LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31));

    private EntradaDeTeste() {
    }

    /**
     * Uma despesa em JSON.
     *
     * @param extras campos opcionais já em JSON, por exemplo {@code "\"tem_nota_fiscal\": true"}
     */
    static String despesa(String id, String data, String categoria, String valor, String... extras) {
        StringBuilder json = new StringBuilder();
        json.append("{\"id\": \"").append(id).append("\", \"data\": \"").append(data)
                .append("\", \"categoria\": \"").append(categoria).append("\", \"valor\": ").append(valor);
        for (String extra : extras) {
            json.append(", ").append(extra);
        }
        return json.append("}").toString();
    }

    static String nota(boolean tem) {
        return "\"tem_nota_fiscal\": " + tem;
    }

    static String fornecedor(String nome) {
        return "\"fornecedor\": \"" + nome + "\"";
    }

    static String descricao(String texto) {
        return "\"descricao\": \"" + texto + "\"";
    }

    /** Valida e cria os itens a partir de despesas em JSON. */
    static List<Item> itens(String... despesas) {
        return ValidadorEntrada.validarItens(LeitorJson.ler("[" + String.join(", ", despesas) + "]"));
    }

    /**
     * O motor só com as etapas de recusa (RN-004 a RN-008, etapas 2 a 6). Nele, um item
     * "em avaliação" é um item que passou por todas as recusas e seguiria para os limites.
     * É com ele que os testes dessas regras dizem "o item segue".
     */
    static Motor motorDeRecusas() {
        return new Motor(List.of(
                new EtapaEstorno(),
                new EtapaCategoria(),
                new EtapaPeriodo(),
                new EtapaNotaFiscal(),
                new EtapaDuplicata()));
    }

    /** Roda as etapas de recusa sobre as despesas, no período de julho. */
    static Contexto avaliar(String... despesas) {
        return motorDeRecusas().avaliar(JULHO, itens(despesas));
    }

    /** Roda as etapas de recusa sobre o exemplo oficial. */
    static Contexto avaliarExemploOficial() throws IOException {
        return avaliarExemploOficial(motorDeRecusas());
    }

    /** Roda o motor completo (recusas e limites) sobre as despesas, no período de julho. */
    static Contexto avaliarComLimites(String... despesas) {
        return new Motor().avaliar(JULHO, itens(despesas));
    }

    /** Roda o motor completo (recusas e limites) sobre o exemplo oficial. */
    static Contexto avaliarExemploOficialComLimites() throws IOException {
        return avaliarExemploOficial(new Motor());
    }

    private static Contexto avaliarExemploOficial(Motor motor) throws IOException {
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        var raiz = LeitorJson.ler(texto);
        Periodo periodo = ValidadorEntrada.validarEstrutura(raiz);
        return motor.avaliar(periodo, ValidadorEntrada.validarItens(raiz.get("despesas")));
    }

    /** O índice do item com o {@code id} dado, para olhar a decisão dele. */
    static int indiceDe(Contexto contexto, String id) {
        for (int i = 0; i < contexto.itens().size(); i++) {
            if (id.equals(contexto.itens().get(i).id())) {
                return i;
            }
        }
        throw new IllegalArgumentException("Não há item com id " + id);
    }

    static Decisao decisaoDe(Contexto contexto, String id) {
        return contexto.decisao(indiceDe(contexto, id));
    }
}
