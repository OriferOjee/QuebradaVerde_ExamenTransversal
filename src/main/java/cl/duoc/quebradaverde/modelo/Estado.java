package cl.duoc.quebradaverde.modelo;

public enum Estado {
    REGISTRADO("Registrado"),
    EN_PROCESO("En proceso"),
    LISTO("Listo"),
    CERRADO("Cerrado");

    private final String texto;

    Estado(String texto) {
        this.texto = texto;
    }

    public Estado siguiente() {
        int pos = this.ordinal() + 1;
        return pos < values().length ? values()[pos] : null;
    }

    public boolean esUltimo() {
        return this == CERRADO;
    }

    @Override
    public String toString() {
        return texto;
    }
}
