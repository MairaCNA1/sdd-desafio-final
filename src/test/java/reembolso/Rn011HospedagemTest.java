package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

/**
 * RN-011, AMB-003 e D-005. Esta classe começa com a leitura de N (T-012); o teto
 * de hospedagem entra na T-015. Os esperados vêm da RN-011 e da seção 7 da spec.
 */
class Rn011HospedagemTest {

    private static BigInteger n(String descricao) {
        return LeitorDiarias.ler(descricao);
    }

    private static BigInteger n(long valor) {
        return BigInteger.valueOf(valor);
    }

    // --- T-012: leitura da quantidade de diárias ---

    @Test
    void rn011_d010_2_diarias_le_2() throws Exception {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        String descricao = contexto.itens().get(EntradaDeTeste.indiceDe(contexto, "d-010")).descricao();

        assertEquals(n(2), n(descricao));
    }

    @Test
    void rn011_d013_3_noites_le_3() throws Exception {
        Contexto contexto = EntradaDeTeste.avaliarExemploOficial();
        String descricao = contexto.itens().get(EntradaDeTeste.indiceDe(contexto, "d-013")).descricao();

        assertEquals(n(3), n(descricao));
    }

    @Test
    void rn011_duas_diarias_por_extenso_vale_1() {
        assertEquals(n(1), n("Hotel, duas diárias"));
    }

    @Test
    void rn011_0_noites_vale_1() {
        assertEquals(n(1), n("Hotel, 0 noites"));
    }

    @Test
    void rn011_0_noites_e_2_diarias_vale_1() {
        // Só a primeira ocorrência vale, e ela é 0.
        assertEquals(n(1), n("Hotel, 0 noites e 2 diarias"));
    }

    @Test
    void rn011_2_diarias_e_0_noites_vale_2() {
        assertEquals(n(2), n("Hotel, 2 diarias e 0 noites"));
    }

    @Test
    void rn011_sem_numero_vale_1() {
        assertEquals(n(1), n("Hotel Central"));
        assertEquals(n(1), n(""));
    }

    @Test
    void rn011_maiusculas_e_acentos_sao_ignorados() {
        assertEquals(n(4), n("HOTEL, 4 DIÁRIAS"));
        assertEquals(n(5), n("Hotel 5 Noites"));
        assertEquals(n(2), n("Hotel 2 diárias"));
        assertEquals(n(3), n("Hotel 3 diaria"));
        assertEquals(n(1), n("Hotel 1 noite"));
    }

    @Test
    void rn011_1_virgula_5_diarias_vale_1() {
        assertEquals(n(1), n("Hotel, 1,5 diarias"));
        assertEquals(n(1), n("Hotel, 1.5 diarias"));
    }

    @Test
    void rn011_numero_enorme_de_diarias_nao_estoura() {
        String enorme = "9".repeat(40);

        assertEquals(new BigInteger(enorme), n("Hotel, " + enorme + " diarias"));
    }

    @Test
    void rn011_espacos_entre_numero_e_palavra_sao_opcionais() {
        assertEquals(n(2), n("Hotel 2diarias"));
        assertEquals(n(2), n("Hotel 2   diarias"));
    }

    @Test
    void rn011_so_vale_a_primeira_ocorrencia() {
        assertEquals(n(3), n("3 noites e depois 7 diarias"));
    }

    @Test
    void rn011_numero_sem_a_palavra_de_diarias_nao_conta() {
        // O 12 não é seguido de diária nem de noite: só o 2 vale.
        assertEquals(n(2), n("Quarto 12, 2 diarias"));
        assertEquals(n(1), n("Quarto 12, reserva 2026"));
    }

    @Test
    void rn011_palavra_colada_em_outra_nao_conta() {
        assertEquals(n(1), n("2 diariass"));
        assertEquals(n(1), n("2 noitesx"));
    }
}
