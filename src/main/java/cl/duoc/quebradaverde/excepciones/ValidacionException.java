package cl.duoc.quebradaverde.excepciones;

public class ValidacionException extends Exception {

    // Guarda el mensaje que explica qué dato corregir.
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
