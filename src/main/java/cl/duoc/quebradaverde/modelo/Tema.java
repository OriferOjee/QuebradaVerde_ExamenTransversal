package cl.duoc.quebradaverde.modelo;

public enum Tema {
    SEMILLAS("Semillas"), COMPOSTAJE("Compostaje"), AGUA("Agua");

    private final String texto;

    Tema(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
