package cl.duoc.quebradaverde.dao;

import cl.duoc.quebradaverde.modelo.Establecimiento;

import java.sql.SQLException;
import java.util.List;

public interface EstablecimientoDAO {
    // Lista los establecimientos registrados.
    List<Establecimiento> listar() throws SQLException;
    // Comprueba si el código ya está registrado.
    boolean existe(String codigo) throws SQLException;
    // Guarda el establecimiento.
    void insertar(Establecimiento establecimiento) throws SQLException;
}
