package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.node.TextNode;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * RN-005 com a tabela da política (T-024): categoria que a tabela não lista, e categoria
 * com limite 0,00, são recusadas. Os esperados vêm da spec 2.0 (RN-005 e seção 9, tabelas
 * 9.1 e 9.2), com a política e o exemplo oficial reais.
 */
class Rn005PoliticaTest {

    /** O motor com as etapas de recusa (2 a 6) sobre a política do envelope e o centro dado. */
    private static Contexto avaliar(String centroCusto, String... despesas) throws IOException {
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();
        Motor motor = new Motor(politica, List.of(
                new EtapaEstorno(), new EtapaCategoria(), new EtapaPeriodo(), new EtapaNotaFiscal(),
                new EtapaDuplicata()));
        var tabela = politica.escolher(centroCusto == null ? null : TextNode.valueOf(centroCusto));
        return motor.avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(despesas), tabela);
    }

    private static String despesa(String id, String categoria, String valor) {
        return EntradaDeTeste.despesa(id, "2026-07-10", categoria, valor, EntradaDeTeste.nota(true));
    }

    private static Decisao decisao(Contexto contexto, String id) {
        return EntradaDeTeste.decisaoDe(contexto, id);
    }

    @Test
    void rn005_categoria_que_a_tabela_nao_lista_e_recusada() throws IOException {
        Contexto c = avaliar("CC-COMERCIAL", despesa("x", "coworking", "50.00"));

        assertEquals(Status.RECUSADO, decisao(c, "x").status());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, "x").motivo().codigo());
        assertEquals("RN-005", decisao(c, "x").motivo().regra());
    }

    @Test
    void rn005_limite_zero_e_categoria_nao_reembolsavel() throws IOException {
        // CC-ENG-PLATAFORMA lista hospedagem com limite 0,00.
        Contexto c = avaliar("CC-ENG-PLATAFORMA", despesa("h", "hospedagem", "480.00"));

        assertEquals(Status.RECUSADO, decisao(c, "h").status());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, "h").motivo().codigo());
        assertEquals(0, decisao(c, "h").valorAprovado().signum());
    }

    @Test
    void rn005_limite_zero_recusa_tambem_valor_zero() throws IOException {
        Contexto c = avaliar("CC-ENG-PLATAFORMA", despesa("h", "hospedagem", "0.00"));

        assertEquals(Status.RECUSADO, decisao(c, "h").status());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, "h").motivo().codigo());
    }

    @Test
    void rn005_mensagem_cita_categoria_e_centro_de_custo() throws IOException {
        Contexto c = avaliar("CC-ENG-PLATAFORMA", despesa("h", "hospedagem", "100.00"),
                despesa("x", "coworking", "10.00"));

        String limiteZero = decisao(c, "h").motivo().mensagem();
        assertTrue(limiteZero.contains("hospedagem"), limiteZero);
        assertTrue(limiteZero.contains("CC-ENG-PLATAFORMA"), limiteZero);
        String naoLista = decisao(c, "x").motivo().mensagem();
        assertTrue(naoLista.contains("coworking"), naoLista);
        assertTrue(naoLista.contains("CC-ENG-PLATAFORMA"), naoLista);
    }

    @Test
    void rn005_mensagem_da_politica_padrao_nao_cita_centro_de_custo() throws IOException {
        Contexto c = avaliar("CC-SUPORTE-N2", despesa("x", "coworking", "10.00"));

        String mensagem = decisao(c, "x").motivo().mensagem();
        assertTrue(mensagem.contains("coworking"), mensagem);
        assertTrue(!mensagem.contains("CC-SUPORTE-N2"), "vale o padrão: " + mensagem);
    }

    @Test
    void rn005_representacao_sob_padrao_e_recusada() throws IOException {
        // f-003 do envelope: representacao de 190,00 sob CC-SUPORTE-N2, que vale o padrão.
        Contexto c = avaliar("CC-SUPORTE-N2", despesa("f-003", "representacao", "190.00"));

        assertEquals(Status.RECUSADO, decisao(c, "f-003").status());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, "f-003").motivo().codigo());
    }

    @Test
    void rn005_representacao_sob_cc_comercial_e_reconhecida() throws IOException {
        Contexto c = avaliar("CC-COMERCIAL", despesa("r", "representacao", "190.00"));

        assertTrue(c.emAvaliacao(0), "segue para as etapas seguintes");
    }

    @Test
    void rn005_cc_adm_sem_hospedagem_recusa_sem_herdar() throws IOException {
        // O padrão lista hospedagem (250,00), mas a tabela de CC-ADM a substitui e não a lista.
        Contexto c = avaliar("CC-ADM", despesa("h", "hospedagem", "200.00"));

        assertEquals(Status.RECUSADO, decisao(c, "h").status());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, "h").motivo().codigo());
    }

    @Test
    void rn005_categoria_listada_com_limite_maior_que_zero_segue() throws IOException {
        Contexto c = avaliar("CC-ENG-PLATAFORMA", despesa("a", "ALIMENTACAO", "10.00"));

        assertTrue(c.emAvaliacao(0));
    }

    // ---- Tabelas 9.1 e 9.2 da spec 2.0 (exemplo oficial) ----

    private static Contexto exemplo(String centroCusto) throws IOException {
        PoliticaReembolso politica = Rn014TabelaTest.politicaDoEnvelope();
        Motor motor = new Motor(politica, List.of(new EtapaEstorno(), new EtapaCategoria()));
        var raiz = LeitorJson.ler(Files.readString(Path.of("exemplos", "despesas-exemplo.json"),
                StandardCharsets.UTF_8));
        Periodo periodo = ValidadorEntrada.validarEstrutura(raiz);
        var tabela = politica.escolher(centroCusto == null ? null : TextNode.valueOf(centroCusto));
        return motor.avaliar(periodo, ValidadorEntrada.validarItens(raiz.get("despesas")), tabela);
    }

    @Test
    void rn005_exemplo_oficial_sob_cc_eng_recusa_d005_d010_e_d013() throws IOException {
        // Tabela 9.2: d-005 (coworking), d-010 e d-013 (hospedagem, limite 0,00) são CATEGORIA_FORA_DA_POLITICA.
        Contexto c = exemplo("CC-ENG-PLATAFORMA");

        for (String id : List.of("d-005", "d-010", "d-013")) {
            assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, id).motivo().codigo(), id);
            assertEquals(Status.RECUSADO, decisao(c, id).status(), id);
        }
        assertTrue(c.emAvaliacao(EntradaDeTeste.indiceDe(c, "d-001")), "alimentação segue");
    }

    @Test
    void rn005_exemplo_oficial_sob_padrao_recusa_so_d005() throws IOException {
        // Tabela 9.1: só d-005 (coworking) é CATEGORIA_FORA_DA_POLITICA. A hospedagem d-010 e d-013 segue.
        Contexto c = exemplo(null);

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, decisao(c, "d-005").motivo().codigo());
        assertTrue(c.emAvaliacao(EntradaDeTeste.indiceDe(c, "d-010")));
        assertTrue(c.emAvaliacao(EntradaDeTeste.indiceDe(c, "d-013")));
        assertEquals(new BigDecimal("0.00"), decisao(c, "d-005").valorAprovado());
    }
}
