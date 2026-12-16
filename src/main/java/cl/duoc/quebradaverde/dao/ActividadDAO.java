package cl.duoc.quebradaverde.dao;

import cl.duoc.quebradaverde.modelo.ActividadAmbiental;
import cl.duoc.quebradaverde.modelo.TipoActividad;

import java.sql.SQLException;
import java.util.List;

public interface ActividadDAO {
    // Lista las actividades con su establecimiento.
    List<ActividadAmbiental> listar() throws SQLException;
    // Comprueba si el código ya está registrado.
    boolean existe(String codigo) throws SQLException;
    // Cuenta las actividades del establecimiento.
    int contarPorEstablecimiento(String codigoEstablecimiento) throws SQLException;
    // Cuenta las actividades del tipo indicado que aún no están cerradas.
    int contarActivasPorTipo(TipoActividad tipo) throws SQLException;
    // Guarda una visita guiada o un taller.
    void insertar(ActividadAmbiental actividad) throws SQLException;
    // Actualiza la actividad sin cambiar su código.
    void actualizar(ActividadAmbiental actividad) throws SQLException;
    // Elimina la actividad por su código.
    void eliminar(String codigo) throws SQLException;
}
