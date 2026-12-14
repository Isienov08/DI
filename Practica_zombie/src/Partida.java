public class Partida {
    private final Dificultad dificultad;
    private final Superviviente superviviente;
    private final GestorDados gestorDados;
    private Habitacion habitacionActual;

    public Partida() {
        this(Dificultad.FACIL, new GestorDados());
    }

    public Partida(Dificultad dificultad) {
        this(dificultad, new GestorDados());
    }

    // Permite controlar las tiradas en las pruebas para reproducir resultados concretos.
    public Partida(Dificultad dificultad, GestorDados gestorDados) {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad no puede ser null.");
        }
        if (gestorDados == null) {
            throw new IllegalArgumentException("El gestor de dados no puede ser null.");
        }

        this.dificultad = dificultad;
        this.superviviente = new Superviviente();
        this.habitacionActual = new Habitacion(1);
        this.gestorDados = gestorDados;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public int getMaxHabitaciones() {
        return dificultad.getMaxHabitaciones();
    }

    public Superviviente getSuperviviente() {
        return superviviente;
    }

    public Habitacion getHabitacionActual() {
        return habitacionActual;
    }

    public boolean avanzarHabitacion() {
        int numeroActual = habitacionActual.getNumeroHabitacion();
        if (habitacionActual.hayZombies() || numeroActual >= getMaxHabitaciones()) {
            return false;
        }

        habitacionActual = new Habitacion(numeroActual + 1);
        return true;
    }

}
