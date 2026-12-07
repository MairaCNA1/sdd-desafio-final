package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * RN-012 (total), AMB-014: {@code total_reembolsavel} é a soma dos
 * {@code valor_aprovado}, com 2 casas. Os esperados vêm da spec: o exemplo da
 * seção 4 (107,20), a lista vazia (total 0,00, seção 7) e a tabela da seção 9.
 */
class Rn012TotalTest {

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    /** O resultado do motor completo, com o total calculado pela RN-012. */
    private static ResultadoCalculo resultadoDe(Contexto contexto) {
        List<ItemResultado> itens = new ArrayList<>();
        for (int i = 0; i < contexto.itens().size(); i++) {
            itens.add(ItemResultado.de(contexto.itens().get(i), contexto.decisao(i)));
        }
        return ResultadoCalculo.de("c-0417", EntradaDeTeste.JULHO.competencia(), itens);
    }

    @Test
    void rn012_total_soma_so_valores_aprovados() {
        // O exemplo da spec, seção 4: d-001 (72,50 cortado a 60,00), d-002 (recusada, 0,00) e d-012 (47,20).
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                EntradaDeTeste.despesa("d-001", "2026-07-03", "alimentacao", "72.50"),
                EntradaDeTeste.despesa("d-002", "2026-07-03", "alimentacao", "38.00"),
                EntradaDeTeste.despesa("d-012", "2026-07-18", "alimentacao", "47.20"));

        assertEquals(v("107.20"), resultadoDe(contexto).totalReembolsavel());
    }

    @Test
    void rn012_so_o_aprovado_conta_e_nao_o_valor_lancado() {
        // 100,00 de transporte (limite de 80,00) soma 80,00. Os recusados e o estorno somam 0,00.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                EntradaDeTeste.despesa("a", "2026-07-06", "transporte_urbano", "100.00"),
                EntradaDeTeste.despesa("b", "2026-07-06", "transporte_urbano", "100.01"),
                EntradaDeTeste.despesa("c", "2026-07-07", "coworking", "89.00"),
                EntradaDeTeste.despesa("d", "2026-04-15", "alimentacao", "41.00"),
                EntradaDeTeste.despesa("e", "2026-07-11", "transporte_urbano", "-45.00"),
                "{\"data\": \"2026-07-09\", \"categoria\": \"alimentacao\", \"valor\": 10.00}");

        assertEquals(v("80.00"), resultadoDe(contexto).totalReembolsavel());
    }

    @Test
    void rn012_total_do_exemplo_oficial_e_a_soma_dos_aprovados_da_tabela() throws IOException {
        // Tabela da seção 9: 60,00 + 0 + 80,00 + 0 + 0 + 54,90 + 0 + 0 + 0 + 480,00 + 33,33 + 47,20 + 0 + 60,00.
        ResultadoCalculo resultado = resultadoDe(EntradaDeTeste.avaliarExemploOficialComLimites());

        assertEquals(v("815.43"), resultado.totalReembolsavel());
        assertEquals(14, resultado.itens().size());
    }

    @Test
    void rn012_total_de_lista_vazia_e_zero() {
        ResultadoCalculo resultado = ResultadoCalculo.de(null, EntradaDeTeste.JULHO.competencia(), List.of());

        assertEquals(v("0.00"), resultado.totalReembolsavel());
        assertTrue(resultado.itens().isEmpty());
    }

    @Test
    void rn012_total_de_itens_todos_recusados_e_zero() {
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                EntradaDeTeste.despesa("a", "2026-07-07", "coworking", "89.00"),
                EntradaDeTeste.despesa("b", "2026-07-11", "alimentacao", "-45.00"));

        assertEquals(v("0.00"), resultadoDe(contexto).totalReembolsavel());
    }

    @Test
    void rn012_total_com_duas_casas() {
        // A soma é em decimal exato, sem erro de ponto flutuante (0,10 + 0,20), e sempre com 2 casas.
        Contexto contexto = EntradaDeTeste.avaliarComLimites(
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "0.10"),
                EntradaDeTeste.despesa("b", "2026-07-10", "alimentacao", "0.20"));

        BigDecimal total = resultadoDe(contexto).totalReembolsavel();
        assertEquals(v("0.30"), total);
        assertEquals(2, total.scale());
    }

    @Test
    void rn012_total_com_duas_casas_tambem_na_saida() {
        // Total inteiro (60,00) e total zero (0,00) saem escritos com 2 casas.
        Contexto um = EntradaDeTeste.avaliarComLimites(
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "72.50"));
        String texto = SerializadorResultado.serializar(resultadoDe(um));
        assertTrue(texto.matches("(?s).*\"total_reembolsavel\"\\s*:\\s*60\\.00\\b.*"), texto);

        String vazio = SerializadorResultado.serializar(
                ResultadoCalculo.de(null, EntradaDeTeste.JULHO.competencia(), List.of()));
        assertTrue(vazio.matches("(?s).*\"total_reembolsavel\"\\s*:\\s*0\\.00\\b.*"), vazio);
    }

    @Test
    void rn012_o_total_e_a_soma_dos_valores_aprovados_dos_itens_do_resultado() throws IOException {
        ResultadoCalculo resultado = resultadoDe(EntradaDeTeste.avaliarExemploOficialComLimites());

        BigDecimal soma = new BigDecimal("0.00");
        for (ItemResultado item : resultado.itens()) {
            soma = soma.add(item.valorAprovado());
        }
        assertEquals(soma, resultado.totalReembolsavel());
    }
}
