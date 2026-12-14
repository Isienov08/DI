import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    @Test
    void constructorPorDefecto_iniciaEnFacilConEstadoInicial() {
        Partida partida = new Partida();

        assertEquals(Dificultad.FACIL, partida.getDificultad());
        assertEquals(5, partida.getMaxHabitaciones());
        assertEquals(1, partida.getHabitacionActual().getNumeroHabitacion());
        assertEquals(1, partida.getHabitacionActual().getNumZombies());
        assertEquals(3, partida.getHabitacionActual().getIntentosBusqueda());
        assertEquals(Superviviente.VIDA_MAX, partida.getSuperviviente().getVidaActual());
    }

    @Test
    void constructorConDificultad_usaSuMaximoDeHabitaciones() {
        Partida partida = new Partida(Dificultad.MEDIO);

        assertEquals(Dificultad.MEDIO, partida.getDificultad());
        assertEquals(7, partida.getMaxHabitaciones());
    }

    @Test
    void constructorConDificultadNula_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Partida(null));
    }

    @Test
    void constructorConGestorDeDadosNulo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Partida(Dificultad.FACIL, null));
    }

    @Test
    void avanzarHabitacion_sinZombies_avanzaYReiniciaLaHabitacion() {
        Partida partida = new Partida();
        partida.getHabitacionActual().eliminarZombie();

        assertTrue(partida.avanzarHabitacion());
        assertEquals(2, partida.getHabitacionActual().getNumeroHabitacion());
        assertEquals(1, partida.getHabitacionActual().getNumZombies());
        assertEquals(3, partida.getHabitacionActual().getIntentosBusqueda());
    }

    @Test
    void avanzarHabitacion_conZombies_noAvanza() {
        Partida partida = new Partida();

        assertFalse(partida.avanzarHabitacion());
        assertEquals(1, partida.getHabitacionActual().getNumeroHabitacion());
    }

    @Test
    void avanzarHabitacion_enLaUltimaHabitacion_noAvanza() {
        Partida partida = new Partida(Dificultad.FACIL);

        for (int numeroHabitacion = 1; numeroHabitacion < partida.getMaxHabitaciones(); numeroHabitacion++) {
            partida.getHabitacionActual().eliminarZombie();
            assertTrue(partida.avanzarHabitacion());
        }
        partida.getHabitacionActual().eliminarZombie();

        assertFalse(partida.avanzarHabitacion());
        assertEquals(partida.getMaxHabitaciones(), partida.getHabitacionActual().getNumeroHabitacion());
    }
}
