package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.TextNode;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import reembolso.PoliticaReembolso.Origem;
import reembolso.PoliticaReembolso.TabelaAplicavel;

/**
 * Escolha da tabela de limites pelo centro de custo (T-023, RN-014, AMB-017 e AMB-018).
 * A política é a do envelope ({@code politica-v4.json}); os limites esperados vêm da spec 2.0
 * (seção 9) e do arquivo, não do código.
 */
class Rn014TabelaTest {

    static PoliticaReembolso politicaDoEnvelope() throws IOException {
        String texto = Files.readString(Path.of("exemplos", "envelope", "politica-v4.json"), StandardCharsets.UTF_8);
        return LeitorPolitica.ler(texto);
    }

    @Test
    void rn014_cc_comercial_usa_tabela_propria() throws IOException {
        TabelaAplicavel t = politicaDoEnvelope().escolher(TextNode.valueOf("CC-COMERCIAL"));

        assertEquals(Origem.CENTRO_CUSTO, t.origem());
        assertEquals(new BigDecimal("90.00"), t.regra("alimentacao").limite());
        assertEquals(new BigDecimal("150.00"), t.regra("transporte_urbano").limite());
        assertEquals(new BigDecimal("400.00"), t.regra("hospedagem").limite());
        assertEquals(new BigDecimal("300.00"), t.regra("representacao").limite());
    }

    @Test
    void rn014_cc_ignora_maiusculas_e_espacos() throws IOException {
        TabelaAplicavel t = politicaDoEnvelope().escolher(TextNode.valueOf("  cc-comercial "));

        assertEquals(Origem.CENTRO_CUSTO, t.origem());
        assertEquals(new BigDecimal("300.00"), t.regra("representacao").limite());
        assertEquals("cc-comercial", t.centroCusto(), "a saída traz o centro da entrada, sem espaços nas pontas");
    }

    @Test
    void rn014_cc_desconhecido_usa_padrao() throws IOException {
        PoliticaReembolso p = politicaDoEnvelope();

        TabelaAplicavel t = p.escolher(TextNode.valueOf("CC-SUPORTE-N2"));

        assertEquals(Origem.PADRAO, t.origem());
        assertEquals("CC-SUPORTE-N2", t.centroCusto());
        assertEquals(new BigDecimal("60.00"), t.regra("alimentacao").limite());
        assertEquals(new BigDecimal("250.00"), t.regra("hospedagem").limite());
        assertSame(p.padrao(), t.regras());
    }

    @Test
    void rn014_cc_ausente_nulo_vazio_ou_numero_usa_padrao() throws IOException {
        PoliticaReembolso p = politicaDoEnvelope();
        JsonNode[] entradas = {null, NullNode.getInstance(), TextNode.valueOf(""), TextNode.valueOf("   "),
                IntNode.valueOf(7)};

        for (JsonNode centro : entradas) {
            TabelaAplicavel t = p.escolher(centro);

            assertEquals(Origem.PADRAO, t.origem(), String.valueOf(centro));
            assertNull(t.centroCusto(), String.valueOf(centro));
            assertSame(p.padrao(), t.regras());
        }
    }

    @Test
    void rn014_tabela_do_cc_nao_herda_do_padrao() throws IOException {
        PoliticaReembolso p = politicaDoEnvelope();

        TabelaAplicavel adm = p.escolher(TextNode.valueOf("CC-ADM"));

        assertEquals(new BigDecimal("45.00"), adm.regra("alimentacao").limite());
        assertNotNull(p.padrao().get("hospedagem"), "o padrão lista hospedagem");
        assertNull(adm.regra("hospedagem"), "CC-ADM não lista hospedagem: não herda os 250,00 do padrão");
        assertNull(adm.regra("representacao"));
    }

    @Test
    void rn014_origem_registra_padrao_ou_centro_custo() throws IOException {
        PoliticaReembolso p = politicaDoEnvelope();

        assertEquals("centro_custo", p.escolher(TextNode.valueOf("CC-ENG-PLATAFORMA")).origem().texto());
        assertEquals("padrao", p.escolher(TextNode.valueOf("CC-QUALQUER")).origem().texto());
        assertEquals("padrao", p.escolher(null).origem().texto());
    }

    @Test
    void rn014_centro_custo_do_colaborador_e_lido_da_entrada() {
        JsonNode com = LeitorJson.ler("{\"colaborador\": {\"id\": \"c\", \"centro_custo\": \"CC-ADM\"}}");
        JsonNode sem = LeitorJson.ler("{\"colaborador\": {\"id\": \"c\"}}");
        JsonNode naoObjeto = LeitorJson.ler("{\"colaborador\": \"abc\"}");

        assertEquals("CC-ADM", ValidadorEntrada.lerCentroCusto(com).textValue());
        assertNull(ValidadorEntrada.lerCentroCusto(sem));
        assertNull(ValidadorEntrada.lerCentroCusto(naoObjeto));
        assertNull(ValidadorEntrada.lerCentroCusto(LeitorJson.ler("{}")));
    }

    @Test
    void rn014_motor_sem_politica_informada_usa_a_tabela_padrao_da_v3() {
        // Transitório (T-031): o Motor() sem argumentos escolhe sempre a tabela padrão, com os valores da v3.
        Contexto contexto = new Motor().avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens());

        assertEquals(Origem.PADRAO, contexto.tabela().origem());
        assertEquals(new BigDecimal("60.00"), contexto.regra("alimentacao").limite());
        assertEquals(new BigDecimal("80.00"), contexto.regra("transporte_urbano").limite());
        assertEquals(new BigDecimal("250.00"), contexto.regra("hospedagem").limite());
        assertNull(contexto.regra("coworking"));
    }
}
