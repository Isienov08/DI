import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GestorDadosTest {

    @Test
    void tirarDado() {
        // Arrange: creamos la instancia a probar
        GestorDados gestor = new GestorDados();

        // Act: ejecutamos el método (por ejemplo, tirando un dado de 6 caras)
        int resultado = gestor.tirarDado(6);

        // Assert: verificamos que el resultado esté en el rango válido [1, 6]
        assertTrue(resultado >= 1 && resultado <= 6, "El resultado debe estar entre 1 y 6");
    }

    @Test
    void numeroAleatorio() {
        int limite = 10;
        // numeroAleatorio permite el 0 y excluye el límite superior.
        Random random = new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals(limite, bound);
                return 0;
            }
        };
        GestorDados gestor = new GestorDados(random);
        int resultado = gestor.numeroAleatorio(limite);

        assertTrue(resultado >= 0 && resultado < limite, "El número debe estar entre 0 y límite - 1");
        assertEquals(0, resultado);
    }
}