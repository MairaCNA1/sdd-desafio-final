package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * RN-009 (dias de viagem), AMB-009 e DT-007. Os esperados vêm da spec: d-010
 * cobre 14 e 15/07, o dia de saída (16/07) não é de viagem, d-013 cobre 22 a 24/07
 * mesmo recusada, hospedagem fora do período cobre dias do período, e hospedagem
 * inválida ou estorno de hospedagem não cobrem.
 */
class Rn009ViagemTest {

    private static LocalDate dia(String data) {
        return LocalDate.parse(data);
    }

    private static CoberturaViagem cobertura(String... despesas) {
        return CoberturaViagem.de(EntradaDeTeste.itens(despesas));
    }

    private static String hotel(String id, String data, String valor, String descricao) {
        return EntradaDeTeste.despesa(id, data, "hospedagem", valor, EntradaDeTeste.descricao(descricao));
    }

    private static void assertViagem(CoberturaViagem cobertura, String... dias) {
        for (String d : dias) {
            assertTrue(cobertura.diaDeViagem(dia(d)), d + " deveria ser dia de viagem");
        }
    }

    private static void assertBase(CoberturaViagem cobertura, String... dias) {
        for (String d : dias) {
            assertFalse(cobertura.diaDeViagem(dia(d)), d + " deveria usar o limite base");
        }
    }

    @Test
    void rn009_d010_cobre_14_e_15_de_julho() throws IOException {
        String texto = Files.readString(Path.of("exemplos", "despesas-exemplo.json"), StandardCharsets.UTF_8);
        List<Item> itens = ValidadorEntrada.validarItens(LeitorJson.ler(texto).get("despesas"));
        // d-013 (22 a 24/07) também está no exemplo. Aqui olham-se só os dias da d-010.
        CoberturaViagem cobertura = CoberturaViagem.de(itens);

        assertViagem(cobertura, "2026-07-14", "2026-07-15");
        assertBase(cobertura, "2026-07-13");
    }

    @Test
    void rn009_dia_de_saida_16_nao_e_viagem() {
        CoberturaViagem cobertura = cobertura(hotel("h", "2026-07-14", "480.00", "Hotel, 2 diarias"));

        assertBase(cobertura, "2026-07-16");
    }

    @Test
    void rn009_d013_recusada_ainda_cobre_22_a_24() throws IOException {
        // d-013 é recusada por falta de nota (SEM_NOTA_FISCAL), mas a cobertura não olha o status.
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, EntradaDeTeste.decisaoDe(contexto, "d-013").motivo().codigo());

        CoberturaViagem cobertura = CoberturaViagem.de(contexto.itens());

        assertViagem(cobertura, "2026-07-22", "2026-07-23", "2026-07-24");
        assertBase(cobertura, "2026-07-21", "2026-07-25");
    }

    @Test
    void rn009_hospedagem_fora_do_periodo_cobre_dias_do_periodo() {
        // 30/06 com 3 diárias, recusada por período: cobre 01 e 02/07.
        String fora = hotel("h", "2026-06-30", "300.00", "Hotel, 3 diarias");
        Contexto contexto = EntradaDeTeste.motorDeRecusas().avaliar(EntradaDeTeste.JULHO, EntradaDeTeste.itens(fora));
        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(0).motivo().codigo());

        CoberturaViagem cobertura = CoberturaViagem.de(contexto.itens());

        assertViagem(cobertura, "2026-06-30", "2026-07-01", "2026-07-02");
        assertBase(cobertura, "2026-07-03");
    }

    @Test
    void rn009_hospedagem_invalida_nao_cobre() {
        // Sem id: DADO_INVALIDO. Mesmo com data e 2 diárias legíveis, não cobre nada.
        String semId = "{\"data\": \"2026-07-14\", \"categoria\": \"hospedagem\", \"valor\": 480.00,"
                + " \"descricao\": \"Hotel, 2 diarias\"}";
        // Sem valor: também inválida.
        String semValor = "{\"id\": \"x\", \"data\": \"2026-07-20\", \"categoria\": \"hospedagem\","
                + " \"descricao\": \"Hotel, 2 diarias\"}";

        CoberturaViagem cobertura = cobertura(semId, semValor);

        assertBase(cobertura, "2026-07-14", "2026-07-15", "2026-07-20", "2026-07-21");
    }

    @Test
    void rn009_estorno_de_hospedagem_nao_cobre() {
        CoberturaViagem cobertura = cobertura(hotel("e", "2026-07-14", "-480.00", "Hotel, 2 diarias"));

        assertBase(cobertura, "2026-07-14", "2026-07-15");
    }

    @Test
    void rn009_hospedagem_de_valor_zero_cobre() {
        CoberturaViagem cobertura = cobertura(hotel("z", "2026-07-14", "0.00", "Hotel, 2 diarias"));

        assertViagem(cobertura, "2026-07-14", "2026-07-15");
    }

    @Test
    void rn009_numero_enorme_de_diarias_nao_enumera_dias() {
        String enorme = "9".repeat(40);
        CoberturaViagem cobertura = cobertura(hotel("h", "2026-07-14", "100.00", "Hotel, " + enorme + " diarias"));

        // Retorna na hora (nenhum dia é enumerado) e cobre do dia da despesa até o fim do calendário.
        assertViagem(cobertura, "2026-07-14", "2026-12-31", "9999-12-31");
        assertBase(cobertura, "2026-07-13");
        assertTrue(cobertura.diaDeViagem(LocalDate.MAX));
    }

    @Test
    void rn009_numero_que_cabe_em_long_mas_passa_do_calendario_nao_estoura() {
        // 10^15 dias passam do último dia que o calendário aceita, mas cabem em um long.
        CoberturaViagem cobertura = cobertura(hotel("h", "2026-07-14", "100.00", "Hotel, 1000000000000000 diarias"));

        assertViagem(cobertura, "2026-07-14", "9999-12-31");
    }

    @Test
    void rn009_hospedagem_sem_numero_cobre_so_o_proprio_dia() {
        CoberturaViagem cobertura = cobertura(hotel("h", "2026-07-14", "100.00", "Hotel Central"));

        assertViagem(cobertura, "2026-07-14");
        assertBase(cobertura, "2026-07-13", "2026-07-15");
    }

    @Test
    void rn009_hospedagem_perto_do_fim_do_calendario_nao_estoura() {
        CoberturaViagem cobertura = cobertura(hotel("h", "9999-12-31", "100.00", "Hotel, 5 diarias"));

        assertViagem(cobertura, "9999-12-31");
    }

    @Test
    void rn009_so_hospedagem_cobre() {
        // Alimentação e transporte não criam viagem, nem com "2 diarias" na descrição.
        String comida = EntradaDeTeste.despesa("a", "2026-07-14", "alimentacao", "50.00",
                EntradaDeTeste.descricao("2 diarias"));
        String taxi = EntradaDeTeste.despesa("t", "2026-07-20", "transporte_urbano", "50.00",
                EntradaDeTeste.descricao("2 diarias"));

        CoberturaViagem cobertura = cobertura(comida, taxi);

        assertBase(cobertura, "2026-07-14", "2026-07-15", "2026-07-20", "2026-07-21");
    }

    @Test
    void rn009_categoria_hospedagem_vale_sem_diferenciar_maiusculas() {
        String hotel = EntradaDeTeste.despesa("h", "2026-07-14", "HOSPEDAGEM", "100.00",
                EntradaDeTeste.descricao("Hotel, 2 diarias"));

        assertViagem(cobertura(hotel), "2026-07-14", "2026-07-15");
    }

    @Test
    void rn009_hospedagem_duplicada_cobre_os_mesmos_dias() {
        // Duas hospedagens iguais: a segunda é DUPLICATA, e a cobertura segue a mesma.
        String a = hotel("a", "2026-07-10", "480.00", "Hotel, 2 diarias");
        String b = hotel("b", "2026-07-10", "480.00", "Hotel, 2 diarias");

        assertViagem(cobertura(a, b), "2026-07-10", "2026-07-11");
    }

    @Test
    void rn009_varias_hospedagens_somam_os_intervalos() {
        CoberturaViagem cobertura = cobertura(
                hotel("a", "2026-07-02", "100.00", "2 diarias"),
                hotel("b", "2026-07-10", "100.00", "3 noites"));

        assertViagem(cobertura, "2026-07-02", "2026-07-03", "2026-07-10", "2026-07-11", "2026-07-12");
        assertBase(cobertura, "2026-07-01", "2026-07-04", "2026-07-09", "2026-07-13");
    }
}
