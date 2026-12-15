package cl.duoc.quebradaverde.modelo;

public enum Dificultad {
    BAJA("Baja"), MEDIA("Media"), ALTA("Alta");

    private final String texto;

    Dificultad(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
