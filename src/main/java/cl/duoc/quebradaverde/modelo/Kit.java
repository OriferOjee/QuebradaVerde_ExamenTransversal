package cl.duoc.quebradaverde.modelo;

public enum Kit {
    BASICO("Basico"), COMPLETO("Completo");

    private final String texto;

    Kit(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
