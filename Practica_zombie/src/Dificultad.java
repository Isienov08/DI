public enum Dificultad {
    FACIL(5),
    MEDIO(7),
    DIFICIL(10);

    private final int maxHabitaciones;

    Dificultad(int maxHabitaciones) {
        this.maxHabitaciones = maxHabitaciones;
    }

    public int getMaxHabitaciones() {
        return maxHabitaciones;
    }
}
