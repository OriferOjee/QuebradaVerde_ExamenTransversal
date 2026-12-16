package cl.duoc.quebradaverde;

public final class Configuracion {

    private Configuracion() { }

    
    // Controla el avance de estado y bloquea cambios al cerrar.
    public static final boolean R1_AVANCE_ESTADO = true;
    
    // Limita las actividades por establecimiento.
    public static final boolean R2_LIMITE_POR_ESTABLECIMIENTO = true;
    
    // Limita las actividades abiertas por tipo.
    public static final boolean R3_CAPACIDAD_POR_TIPO = true;
    
    // Aplica el descuento por cantidad de actividades.
    public static final boolean R4_DESCUENTO_CANTIDAD = true;

    
    // Colorea las filas según el estado.
    public static final boolean I2_ESTADO_EN_TABLA = true;
    
    // Permite filtrar por tipo de actividad.
    public static final boolean I3_FILTRO_POR_TIPO = true;
    
    // Muestra la cantidad de actividades y su valor total.
    public static final boolean I4_INDICADORES = true;

    public static final int MAX_POR_ESTABLECIMIENTO = 5;   // R2
    public static final int MAX_ACTIVAS_POR_TIPO = 8;      // R3
    public static final int MIN_PARA_DESCUENTO = 3;        // R4
}
