package cl.duoc.quebradaverde.modelo;

public enum TipoActividad {
    VISITA_GUIADA("Visita guiada"), TALLER("Taller");

    private final String texto;

    TipoActividad(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
