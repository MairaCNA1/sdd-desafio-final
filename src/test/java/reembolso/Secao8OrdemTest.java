package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Ordem de aplicação das regras (spec, seção 8) e AMB-013: um item que falha em
 * mais de uma regra recebe o motivo da regra de menor número, ou seja, da
 * primeira etapa. Itens decididos não voltam a ser avaliados. O item inválido
 * não entra em nenhuma etapa.
 */
class Secao8OrdemTest {

    /** Etapa de teste que decide todo item em avaliação com um motivo dado. */
    private static EtapaPorItem decideTudoCom(CodigoMotivo codigo, String regra) {
        return new EtapaPorItem() {
            @Override
            protected Decisao avaliar(Item item, Contexto contexto) {
                return Decisao.recusado(codigo, regra, "decidido por " + regra);
            }
        };
    }

    private static List<Item> doisItens() {
        return EntradaDeTeste.itens(
                EntradaDeTeste.despesa("a", "2026-07-03", "alimentacao", "10.00"),
                EntradaDeTeste.despesa("b", "2026-07-03", "alimentacao", "20.00"));
    }

    @Test
    void secao8_primeira_regra_decide_o_motivo() {
        // As duas etapas decidiriam os dois itens. Vale a primeira da lista.
        Motor motor = new Motor(List.of(
                decideTudoCom(CodigoMotivo.FORA_DO_PERIODO, "RN-006"),
                decideTudoCom(CodigoMotivo.SEM_NOTA_FISCAL, "RN-007")));

        Contexto contexto = motor.avaliar(EntradaDeTeste.JULHO, doisItens());

        for (int i = 0; i < 2; i++) {
            assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(i).motivo().codigo());
            assertEquals("RN-006", contexto.decisao(i).motivo().regra());
        }
    }

    @Test
    void secao8_a_segunda_etapa_decide_o_que_a_primeira_deixou_passar() {
        Etapa soOPrimeiro = new EtapaPorItem() {
            @Override
            protected Decisao avaliar(Item item, Contexto contexto) {
                return "a".equals(item.id())
                        ? Decisao.recusado(CodigoMotivo.FORA_DO_PERIODO, "RN-006", "x") : null;
            }
        };
        Motor motor = new Motor(List.of(soOPrimeiro, decideTudoCom(CodigoMotivo.SEM_NOTA_FISCAL, "RN-007")));

        Contexto contexto = motor.avaliar(EntradaDeTeste.JULHO, doisItens());

        assertEquals(CodigoMotivo.FORA_DO_PERIODO, contexto.decisao(0).motivo().codigo());
        assertEquals(CodigoMotivo.SEM_NOTA_FISCAL, contexto.decisao(1).motivo().codigo());
    }

    @Test
    void secao8_as_etapas_rodam_na_ordem_da_lista() {
        List<String> ordem = new ArrayList<>();
        Motor motor = new Motor(List.of(
                contexto -> ordem.add("primeira"),
                contexto -> ordem.add("segunda"),
                contexto -> ordem.add("terceira")));

        motor.avaliar(EntradaDeTeste.JULHO, doisItens());

        assertEquals(List.of("primeira", "segunda", "terceira"), ordem);
    }

    @Test
    void secao8_item_invalido_e_decidido_antes_e_nao_entra_em_nenhuma_etapa() {
        // RN-001: o item DADO_INVALIDO não entra em nenhum cálculo. Aqui ele tem valor negativo,
        // mas continua DADO_INVALIDO (e não vira estorno), porque falta o id.
        List<Item> itens = EntradaDeTeste.itens(
                "{\"data\": \"2026-07-03\", \"categoria\": \"alimentacao\", \"valor\": -5}",
                EntradaDeTeste.despesa("b", "2026-07-03", "alimentacao", "20.00"));
        List<String> vistos = new ArrayList<>();
        Etapa espiao = contexto -> {
            for (int i = 0; i < contexto.itens().size(); i++) {
                if (contexto.emAvaliacao(i)) {
                    vistos.add(String.valueOf(contexto.itens().get(i).id()));
                }
            }
        };

        Contexto contexto = new Motor(List.of(espiao, new EtapaEstorno())).avaliar(EntradaDeTeste.JULHO, itens);

        assertEquals(List.of("b"), vistos, "a etapa só vê o item válido");
        assertEquals(CodigoMotivo.DADO_INVALIDO, contexto.decisao(0).motivo().codigo());
        assertEquals(Status.RECUSADO, contexto.decisao(0).status());
        assertTrue(contexto.emAvaliacao(1));
    }

    @Test
    void secao8_item_decidido_nao_e_decidido_de_novo() {
        Contexto contexto = new Contexto(EntradaDeTeste.JULHO, doisItens(), Politica.v3(), Politica.v3().escolher(null));
        contexto.decidir(0, Decisao.recusado(CodigoMotivo.DUPLICATA, "RN-008", "x"));

        assertThrows(IllegalStateException.class,
                () -> contexto.decidir(0, Decisao.recusado(CodigoMotivo.SEM_NOTA_FISCAL, "RN-007", "y")));
        assertEquals(CodigoMotivo.DUPLICATA, contexto.decisao(0).motivo().codigo());
    }

    @Test
    void secao8_motor_sem_etapas_deixa_os_itens_validos_em_avaliacao() {
        Contexto contexto = new Motor(List.of()).avaliar(EntradaDeTeste.JULHO, doisItens());

        assertTrue(contexto.emAvaliacao(0));
        assertTrue(contexto.emAvaliacao(1));
    }
}
