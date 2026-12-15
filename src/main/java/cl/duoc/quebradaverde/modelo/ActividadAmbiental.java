package cl.duoc.quebradaverde.modelo;

import java.time.LocalDate;

public abstract class ActividadAmbiental implements IValorizable {
    private final String codigo;
    private String descripcion;
    private final LocalDate fechaRegistro;
    private int participantes;
    private int duracionHoras;
    private Estado estado;
    private Establecimiento establecimiento;

    private boolean conDescuento;

    protected ActividadAmbiental(String codigo, String descripcion, LocalDate fechaRegistro,
                                 int participantes, int duracionHoras, Estado estado,
                                 Establecimiento establecimiento) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
        this.participantes = participantes;
        this.duracionHoras = duracionHoras;
        this.estado = estado;
        this.establecimiento = establecimiento;
    }

    public abstract TipoActividad getTipo();

    public int getValorFinal() {
        int valor = calcularValor();
        if (conDescuento) {
            valor = (int) Math.round(valor * 0.9);
        }
        return valor;
    }

    public String getCodigo() { return codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }

    public int getParticipantes() { return participantes; }
    public void setParticipantes(int participantes) { this.participantes = participantes; }

    public int getDuracionHoras() { return duracionHoras; }
    public void setDuracionHoras(int duracionHoras) { this.duracionHoras = duracionHoras; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public Establecimiento getEstablecimiento() { return establecimiento; }
    public void setEstablecimiento(Establecimiento establecimiento) { this.establecimiento = establecimiento; }

    public boolean isConDescuento() { return conDescuento; }
    public void setConDescuento(boolean conDescuento) { this.conDescuento = conDescuento; }

    public String getNombreEstablecimiento() {
        return establecimiento == null ? "" : establecimiento.getNombre();
    }
}
