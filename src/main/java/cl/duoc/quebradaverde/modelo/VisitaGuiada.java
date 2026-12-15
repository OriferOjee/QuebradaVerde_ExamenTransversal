package cl.duoc.quebradaverde.modelo;

import java.time.LocalDate;

public class VisitaGuiada extends ActividadAmbiental {
    public static final int VALOR_PERSONA_HORA = 2000;
    public static final int VALOR_PERSONA_KM = 1000;
    public static final int RECARGO_DIFICULTAD_ALTA = 3000;

    private Dificultad dificultad;
    private double longitudKm;

    public VisitaGuiada(String codigo, String descripcion, LocalDate fechaRegistro,
                        int participantes, int duracionHoras, Estado estado,
                        Establecimiento establecimiento, Dificultad dificultad, double longitudKm) {
        super(codigo, descripcion, fechaRegistro, participantes, duracionHoras, estado, establecimiento);
        this.dificultad = dificultad;
        this.longitudKm = longitudKm;
    }

    @Override
    public int calcularValor() {
        int p = getParticipantes();
        double valor = p * getDuracionHoras() * VALOR_PERSONA_HORA
                + p * longitudKm * VALOR_PERSONA_KM;
        if (dificultad == Dificultad.ALTA) {
            valor += p * RECARGO_DIFICULTAD_ALTA;
        }
        return (int) Math.round(valor);
    }

    @Override
    public TipoActividad getTipo() {
        return TipoActividad.VISITA_GUIADA;
    }

    public Dificultad getDificultad() { return dificultad; }
    public void setDificultad(Dificultad dificultad) { this.dificultad = dificultad; }

    public double getLongitudKm() { return longitudKm; }
    public void setLongitudKm(double longitudKm) { this.longitudKm = longitudKm; }
}
