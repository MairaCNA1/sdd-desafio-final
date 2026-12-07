package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Casos de borda da seção 7 da spec que cruzam regras, exercitados pelo cálculo
 * completo ({@link Motor#calcular}). Os esperados vêm da tabela da seção 7 e da RN-001.
 */
class Secao7BordaTest {

    private static final String PERIODO = "\"periodo\": {\"competencia\": \"2026-07\","
            + " \"inicio\": \"2026-07-01\", \"fim\": \"2026-07-31\"}";

    private static ResultadoCalculo calcular(String... despesas) {
        return calcularComColaborador("\"colaborador\": {\"id\": \"c-1\"}, ", despesas);
    }

    private static ResultadoCalculo calcularComColaborador(String colaborador, String... despesas) {
        return new Motor().calcular(LeitorJson.ler("{" + colaborador + PERIODO + ", \"despesas\": ["
                + String.join(", ", despesas) + "]}"));
    }

    @Test
    void secao7_itens_invalidos_nao_derrubam_o_calculo_dos_demais() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "50.00"),
                "{\"data\": \"2026-07-09\", \"categoria\": \"alimentacao\", \"valor\": 10.00}",
                "{\"id\": \"c\", \"data\": \"2026-07-09\", \"categoria\": \"alimentacao\", \"valor\": \"abc\"}",
                "42",
                EntradaDeTeste.despesa("b", "2026-07-09", "alimentacao", "10.00"));

        assertEquals(5, resultado.itens().size());
        assertEquals(CodigoMotivo.DADO_INVALIDO, resultado.itens().get(1).motivo().codigo());
        assertEquals(CodigoMotivo.DADO_INVALIDO, resultado.itens().get(2).motivo().codigo());
        assertEquals(CodigoMotivo.DADO_INVALIDO, resultado.itens().get(3).motivo().codigo());
        // Os dois itens válidos usam o limite de 60,00 sem que os inválidos consumam saldo.
        assertEquals(new BigDecimal("50.00"), resultado.itens().get(0).valorAprovado());
        assertEquals(new BigDecimal("10.00"), resultado.itens().get(4).valorAprovado());
        assertEquals(new BigDecimal("60.00"), resultado.totalReembolsavel());
        // A posição distingue os itens sem id.
        assertEquals(2, resultado.itens().get(1).posicao());
        assertEquals(4, resultado.itens().get(3).posicao());
    }

    @Test
    void secao7_item_invalido_nao_entra_em_duplicata_nem_em_viagem() {
        // Uma hospedagem sem valor (inválida) não cobre dia de viagem, e a cópia válida segue normal.
        ResultadoCalculo resultado = calcular(
                "{\"id\": \"h\", \"data\": \"2026-07-14\", \"categoria\": \"hospedagem\","
                        + " \"descricao\": \"Hotel, 2 diarias\"}",
                EntradaDeTeste.despesa("a", "2026-07-14", "alimentacao", "75.00"));

        assertEquals(CodigoMotivo.DADO_INVALIDO, resultado.itens().get(0).motivo().codigo());
        assertEquals(new BigDecimal("60.00"), resultado.itens().get(1).valorAprovado());
    }

    @Test
    void secao7_colaborador_ausente_gera_colaborador_id_nulo() {
        ResultadoCalculo ausente = calcularComColaborador("",
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "10.00"));
        assertNull(ausente.colaboradorId());
        assertEquals(new BigDecimal("10.00"), ausente.totalReembolsavel());

        assertNull(calcularComColaborador("\"colaborador\": {\"nome\": \"Ana\"}, ").colaboradorId());
        assertNull(calcularComColaborador("\"colaborador\": \"abc\", ").colaboradorId());
        assertNull(calcularComColaborador("\"colaborador\": {\"id\": 7}, ").colaboradorId());
        assertEquals("c-1", calcular().colaboradorId());
    }

    @Test
    void secao7_item_valor_zero_e_despesa_comum() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("z", "2026-07-09", "alimentacao", "0.00"),
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "60.00"));

        ItemResultado zero = resultado.itens().get(0);
        assertEquals(Status.APROVADO, zero.status());
        assertEquals(new BigDecimal("0.00"), zero.valorAprovado());
        assertEquals(CodigoMotivo.DENTRO_DO_LIMITE, zero.motivo().codigo());
        // O zero não consome saldo: a despesa seguinte recebe o limite inteiro.
        assertEquals(new BigDecimal("60.00"), resultado.itens().get(1).valorAprovado());
    }

    @Test
    void secao7_mensagem_da_duplicata_cita_o_id_mantido() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("d-006", "2026-07-09", "alimentacao", "54.90",
                        EntradaDeTeste.fornecedor("Bistro Central")),
                EntradaDeTeste.despesa("d-007", "2026-07-09", "alimentacao", "54.90",
                        EntradaDeTeste.fornecedor("Bistro Central")));

        ItemResultado duplicata = resultado.itens().get(1);
        assertEquals(CodigoMotivo.DUPLICATA, duplicata.motivo().codigo());
        assertEquals("RN-008", duplicata.motivo().regra());
        assertTrue(duplicata.motivo().mensagem().contains("d-006"), duplicata.motivo().mensagem());
        assertEquals(new BigDecimal("54.90"), resultado.totalReembolsavel());
    }

    @Test
    void secao7_fora_do_periodo_e_sem_nota_recebe_fora_do_periodo() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("a", "2026-04-15", "alimentacao", "150.00", EntradaDeTeste.nota(false)));

        assertEquals(CodigoMotivo.FORA_DO_PERIODO, resultado.itens().get(0).motivo().codigo());
    }

    @Test
    void secao7_categoria_vazia_e_com_acento_sao_fora_da_politica() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("a", "2026-07-09", "", "10.00"),
                EntradaDeTeste.despesa("b", "2026-07-09", "alimentação", "10.00"));

        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, resultado.itens().get(0).motivo().codigo());
        assertEquals(CodigoMotivo.CATEGORIA_FORA_DA_POLITICA, resultado.itens().get(1).motivo().codigo());
        assertEquals(new BigDecimal("0.00"), resultado.totalReembolsavel());
    }

    @Test
    void secao7_alimentacao_150_sem_nota_e_depois_50_paga_os_50() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("a", "2026-07-09", "alimentacao", "150.00", EntradaDeTeste.nota(false)),
                EntradaDeTeste.despesa("b", "2026-07-09", "alimentacao", "50.00"));

        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, resultado.itens().get(0).motivo().codigo());
        assertEquals(new BigDecimal("50.00"), resultado.itens().get(1).valorAprovado());
    }

    @Test
    void secao7_estorno_de_hospedagem_nao_cobre_viagem_e_sai_ignorado() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("e", "2026-07-14", "hospedagem", "-480.00",
                        EntradaDeTeste.descricao("Hotel, 2 diarias")),
                EntradaDeTeste.despesa("a", "2026-07-14", "alimentacao", "75.00"));

        assertEquals(Status.IGNORADO, resultado.itens().get(0).status());
        assertNull(resultado.itens().get(0).detalhes());
        assertEquals(new BigDecimal("60.00"), resultado.itens().get(1).valorAprovado());
    }

    @Test
    void secao7_hospedagem_sem_numero_de_diarias_paga_ate_250() {
        ResultadoCalculo resultado = calcular(
                EntradaDeTeste.despesa("h", "2026-07-14", "hospedagem", "300.00",
                        EntradaDeTeste.descricao("Hotel Central"), EntradaDeTeste.nota(true)));

        assertEquals(Status.APROVADO_PARCIAL, resultado.itens().get(0).status());
        assertEquals(new BigDecimal("250.00"), resultado.itens().get(0).valorAprovado());
        assertEquals(CodigoMotivo.LIMITE_HOSPEDAGEM, resultado.itens().get(0).motivo().codigo());
    }
}
