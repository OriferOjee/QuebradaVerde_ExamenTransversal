package cl.duoc.quebradaverde.dao;

import cl.duoc.quebradaverde.modelo.Establecimiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class EstablecimientoOracleDAO implements EstablecimientoDAO {

    // Lista los establecimientos registrados.
    @Override
    public List<Establecimiento> listar() throws SQLException {
        String sql = "SELECT codigo, nombre FROM establecimiento ORDER BY nombre";
        List<Establecimiento> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Establecimiento(rs.getString("codigo"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    // Comprueba si el código ya está registrado.
    @Override
    public boolean existe(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM establecimiento WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Guarda el establecimiento.
    @Override
    public void insertar(Establecimiento e) throws SQLException {
        String sql = "INSERT INTO establecimiento (codigo, nombre) VALUES (?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getCodigo());
            ps.setString(2, e.getNombre());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el establecimiento.");
            }
        }
    }
}
