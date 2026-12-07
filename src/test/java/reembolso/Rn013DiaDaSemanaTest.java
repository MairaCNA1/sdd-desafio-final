package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * RN-013, AMB-012: o dia da semana e o texto da descrição (fora a leitura das
 * diárias) não alteram nenhum cálculo. O esperado vem da spec: d-012 (sábado,
 * "plantao", 47,20) é pago por inteiro.
 */
class Rn013DiaDaSemanaTest {

    private static ResultadoCalculo calcular(String... despesas) {
        return new Motor().calcular(LeitorJson.ler("{\"periodo\": {\"competencia\": \"2026-07\","
                + " \"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}, \"despesas\": ["
                + String.join(", ", despesas) + "]}"));
    }

    @Test
    void rn013_d012_sabado_e_plantao_nao_muda_o_calculo() throws IOException {
        String texto = java.nio.file.Files.readString(java.nio.file.Path.of("exemplos", "despesas-exemplo.json"),
                java.nio.charset.StandardCharsets.UTF_8);
        ItemResultado d012 = new Motor().calcular(LeitorJson.ler(texto)).itens().get(11);

        assertEquals("d-012", d012.id());
        assertEquals(DayOfWeek.SATURDAY, LocalDate.of(2026, 7, 18).getDayOfWeek());
        assertEquals(Status.APROVADO, d012.status());
        assertEquals(new BigDecimal("47.20"), d012.valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, d012.motivo().codigo());
    }

    @Test
    void rn013_todos_os_dias_da_semana_recebem_o_mesmo_limite() {
        // 06/07/2026 é segunda e 12/07/2026 é domingo: 7 dias seguidos, cada um com 72,50 de alimentação.
        String[] despesas = new String[7];
        for (int i = 0; i < 7; i++) {
            despesas[i] = EntradaDeTeste.despesa("d" + i, "2026-07-" + String.format("%02d", 6 + i),
                    "alimentacao", "72.50");
        }

        ResultadoCalculo resultado = calcular(despesas);

        for (ItemResultado item : resultado.itens()) {
            assertEquals(Status.APROVADO_PARCIAL, item.status(), item.id());
            assertEquals(new BigDecimal("60.00"), item.valorAprovado(), item.id());
        }
        assertEquals(new BigDecimal("420.00"), resultado.totalReembolsavel());
    }

    @Test
    void rn013_a_descricao_nao_altera_o_calculo() {
        // Palavras como plantão, domingo, feriado ou fim de semana não mudam nada.
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("a", "2026-07-12", "alimentacao", "47.20",
                        EntradaDeTeste.descricao("Almoco de domingo - plantao de feriado")),
                EntradaDeTeste.despesa("b", "2026-07-13", "alimentacao", "47.20",
                        EntradaDeTeste.descricao("")));

        assertEquals(new BigDecimal("94.40"), resultado.totalReembolsavel());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, resultado.itens().get(0).motivo().codigo());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, resultado.itens().get(1).motivo().codigo());
    }

    @Test
    void rn013_a_descricao_so_vale_para_as_diarias_da_hospedagem() {
        // "2 diarias" na descrição de uma alimentação não amplia nada: o limite continua 60,00.
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "75.00",
                        EntradaDeTeste.descricao("Almoco, 2 diarias")));

        assertEquals(new BigDecimal("60.00"), resultado.itens().get(0).valorAprovado());
    }
}
