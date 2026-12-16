package cl.duoc.quebradaverde.modelo;

import java.time.LocalDate;

public class Taller extends ActividadAmbiental {
    public static final int VALOR_PERSONA_HORA = 2000;
    public static final int RECARGO_KIT_COMPLETO = 2000;

    private Tema tema;
    private Kit kit;

    public Taller(String codigo, String descripcion, LocalDate fechaRegistro,
                  int participantes, int duracionHoras, Estado estado,
                  Establecimiento establecimiento, Tema tema, Kit kit) {
        super(codigo, descripcion, fechaRegistro, participantes, duracionHoras, estado, establecimiento);
        this.tema = tema;
        this.kit = kit;
    }

    @Override
    public int calcularValor() {
        int p = getParticipantes();
        int valor = p * getDuracionHoras() * VALOR_PERSONA_HORA;
        if (kit == Kit.COMPLETO) {
            valor += p * RECARGO_KIT_COMPLETO;
        }
        return valor;
    }

    @Override
    public TipoActividad getTipo() {
        return TipoActividad.TALLER;
    }

    public Tema getTema() { return tema; }
    public void setTema(Tema tema) { this.tema = tema; }

    public Kit getKit() { return kit; }
    public void setKit(Kit kit) { this.kit = kit; }
}
