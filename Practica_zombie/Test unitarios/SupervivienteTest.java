import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SupervivienteTest {

    @Test
    void usarBotiquinConVidaLlenaNoSuperaVidaMax() {
        Superviviente s = new Superviviente();   // Arrange
        s.recogerBotiquin();

        boolean curado = s.usarBotiquin();       // Act

        assertTrue(curado);                      // Assert
        assertEquals(Superviviente.VIDA_MAX, s.getVidaActual());
        assertFalse(s.isBotiquin());
    }

    @Test
    void ataca_conArmas_sumaBonificacionSinCambiarLasCarasDelDado() {
        Superviviente superviviente = new Superviviente();
        superviviente.anadirArma();
        superviviente.anadirArma();
        Random random = new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals(Superviviente.ATAQUE_BASE, bound);
                return bound - 1;
            }
        };

        // Verifica que las armas añaden +2 al resultado de un dado de ataque base.
        assertEquals(6, superviviente.ataca(new GestorDados(random)));
    }
}