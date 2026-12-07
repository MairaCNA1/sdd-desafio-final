package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/**
 * RN-003 (normalização de categoria) e AMB-010. Os resultados esperados vêm da
 * spec: a categoria é comparada ignorando maiúsculas e espaços nas pontas, e
 * nada além disso; as reconhecidas são alimentacao, transporte_urbano e hospedagem.
 */
class Rn003CategoriaTest {

    private static boolean reconhecida(String categoria) {
        return Politica.categoriaReconhecida(Normalizacao.normalizarCategoria(categoria));
    }

    @Test
    void rn003_alimentacao_maiuscula_vira_alimentacao() throws Exception {
        assertEquals("alimentacao", Normalizacao.normalizarCategoria("ALIMENTACAO"));
        assertTrue(reconhecida("ALIMENTACAO"));

        // d-014 do exemplo oficial: categoria "ALIMENTACAO", tratada como alimentacao.
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        List<Item> itens = ValidadorEntrada.validarItens(LeitorJson.ler(texto).get("despesas"));
        Item d014 = itens.get(13);
        assertEquals("d-014", d014.id());
        assertEquals("ALIMENTACAO", d014.categoria());              // o original é preservado
        assertEquals("alimentacao", d014.categoriaNormalizada());   // e a normalizada é a da política
    }

    @Test
    void rn003_espacos_nas_pontas_sao_ignorados() {
        assertEquals("transporte_urbano", Normalizacao.normalizarCategoria("  transporte_urbano  "));
        assertEquals("hospedagem", Normalizacao.normalizarCategoria(" Hospedagem"));
        assertEquals("alimentacao", Normalizacao.normalizarCategoria("alimentacao "));
        assertTrue(reconhecida("  TRANSPORTE_URBANO "));
    }

    @Test
    void rn003_categoria_com_acento_nao_e_reconhecida() {
        // Spec: "alimentação", com acento, não é reconhecida. Os acentos não são removidos.
        assertEquals("alimentação", Normalizacao.normalizarCategoria("alimentação"));
        assertFalse(reconhecida("alimentação"));
        assertFalse(reconhecida("ALIMENTAÇÃO"));
        assertFalse(reconhecida("hospedagém"));
    }

    @Test
    void rn003_separador_diferente_nao_e_reconhecido() {
        // Spec: nem acentuação nem separadores diferentes. Só maiúsculas e espaços nas pontas.
        assertFalse(reconhecida("transporte-urbano"));
        assertFalse(reconhecida("transporte urbano"));
        assertFalse(reconhecida("transporteurbano"));
        assertFalse(reconhecida("transporte_ urbano"));
    }

    @Test
    void rn003_categorias_reconhecidas_sao_so_as_tres_da_politica() {
        assertTrue(reconhecida("alimentacao"));
        assertTrue(reconhecida("transporte_urbano"));
        assertTrue(reconhecida("hospedagem"));
        assertTrue(reconhecida("HoSpEdAgEm"));
    }

    @Test
    void rn003_sinonimos_nao_sao_reconhecidos() {
        // Spec: sem sinônimos. "coworking" é o d-005 do exemplo oficial.
        assertFalse(reconhecida("coworking"));
        assertFalse(reconhecida("comida"));
        assertFalse(reconhecida("transporte"));
        assertFalse(reconhecida("hotel"));
        assertFalse(reconhecida(""));
        assertFalse(reconhecida("   "));
    }

    @Test
    void rn003_maiusculas_nao_dependem_do_idioma_da_maquina() {
        // Com o idioma turco, "I" maiúsculo viraria "ı" (sem ponto) se o idioma padrão fosse usado.
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            // "ALIMENTACAO" tem a letra I, que é a que muda no idioma turco.
            assertEquals("alimentacao", Normalizacao.normalizarCategoria("ALIMENTACAO"));
            assertTrue(reconhecida("ALIMENTACAO"));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void rn003_item_guarda_a_categoria_original_e_a_normalizada() {
        Item item = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"categoria\": \" Alimentacao \", \"valor\": 10}]"))
                .get(0);
        assertEquals(" Alimentacao ", item.categoria());
        assertEquals("alimentacao", item.categoriaNormalizada());
    }

    @Test
    void rn003_item_invalido_com_categoria_sai_com_a_categoria_normalizada() {
        // RN-001: no item inválido, a categoria, quando existe, sai normalizada.
        Item semValor = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"categoria\": \"ALIMENTACAO\"}]")).get(0);
        assertFalse(semValor.valido());
        assertEquals("alimentacao", semValor.categoriaNormalizada());
    }

    @Test
    void rn003_item_sem_categoria_ou_com_categoria_invalida_tem_categoria_normalizada_nula() {
        Item ausente = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"valor\": 10}]")).get(0);
        assertNull(ausente.categoriaNormalizada());
        Item numerica = ValidadorEntrada.validarItens(LeitorJson.ler(
                "[{\"id\": \"d-1\", \"data\": \"2026-07-03\", \"categoria\": 3, \"valor\": 10}]")).get(0);
        assertNull(numerica.categoriaNormalizada());
    }
}
