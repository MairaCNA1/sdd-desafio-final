package reembolso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Testes de infraestrutura da T-001. Não exercitam regra de negócio. */
class InfraTest {

    @Test
    void infra_pacote_carrega() {
        // O pacote e a classe de entrada existem e carregam.
        assertEquals("reembolso", Main.class.getPackageName());
        assertTrue(Runtime.version().feature() >= 21, "o projeto exige Java 21 ou superior");
    }

    @Test
    void infra_ajuda_lista_o_subcomando_calcular_e_termina_com_zero() {
        ByteArrayOutputStream bufferSaida = new ByteArrayOutputStream();
        ByteArrayOutputStream bufferErro = new ByteArrayOutputStream();

        int codigo = Main.executar(
                new String[] {"--help"},
                new PrintStream(bufferSaida, true, StandardCharsets.UTF_8),
                new PrintStream(bufferErro, true, StandardCharsets.UTF_8));

        assertEquals(0, codigo);
        assertTrue(bufferSaida.toString(StandardCharsets.UTF_8).contains("calcular"));
        assertEquals("", bufferErro.toString(StandardCharsets.UTF_8));
    }
}
