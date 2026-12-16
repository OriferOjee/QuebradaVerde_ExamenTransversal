package cl.duoc.quebradaverde.dao;

import cl.duoc.quebradaverde.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class ActividadOracleDAO implements ActividadDAO {

    private static final String SELECT_BASE =
            "SELECT a.codigo, a.tipo, a.descripcion, a.fecha_registro, a.participantes, "
          + "       a.duracion_horas, a.estado, a.dificultad, a.longitud_km, a.tema, a.kit, "
          + "       e.codigo AS est_codigo, e.nombre AS est_nombre "
          + "FROM actividad a JOIN establecimiento e ON a.codigo_establecimiento = e.codigo ";

    // Lista las actividades con su establecimiento.
    @Override
    public List<ActividadAmbiental> listar() throws SQLException {
        List<ActividadAmbiental> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY a.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(convertir(rs));
            }
        }
        return lista;
    }

    // Comprueba si el código ya está registrado.
    @Override
    public boolean existe(String codigo) throws SQLException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM actividad WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    
    // Cuenta las actividades del establecimiento.
    @Override
    public int contarPorEstablecimiento(String codigoEstablecimiento) throws SQLException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM actividad WHERE codigo_establecimiento = ?")) {
            ps.setString(1, codigoEstablecimiento);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    
    // Cuenta las actividades del tipo indicado que aún no están cerradas.
    @Override
    public int contarActivasPorTipo(TipoActividad tipo) throws SQLException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM actividad WHERE tipo = ? AND estado <> ?")) {
            ps.setString(1, tipo.name());
            ps.setString(2, Estado.CERRADO.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Guarda una visita guiada o un taller.
    @Override
    public void insertar(ActividadAmbiental a) throws SQLException {
        String sql = "INSERT INTO actividad (codigo, tipo, descripcion, fecha_registro, participantes, "
                + "duracion_horas, estado, dificultad, longitud_km, tema, kit, codigo_establecimiento) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getTipo().name());
            ps.setString(3, a.getDescripcion());
            ps.setDate(4, Date.valueOf(a.getFechaRegistro()));
            ps.setInt(5, a.getParticipantes());
            ps.setInt(6, a.getDuracionHoras());
            ps.setString(7, a.getEstado().name());
            llenarDatosPropios(ps, a, 8);
            ps.setString(12, a.getEstablecimiento().getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar la actividad. Actualice el listado e intente nuevamente.");
            }
        }
    }

    
    // Actualiza la actividad sin cambiar su código.
    @Override
    public void actualizar(ActividadAmbiental a) throws SQLException {
        String sql = "UPDATE actividad SET descripcion = ?, participantes = ?, duracion_horas = ?, "
                + "estado = ?, dificultad = ?, longitud_km = ?, tema = ?, kit = ?, "
                + "codigo_establecimiento = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getDescripcion());
            ps.setInt(2, a.getParticipantes());
            ps.setInt(3, a.getDuracionHoras());
            ps.setString(4, a.getEstado().name());
            llenarDatosPropios(ps, a, 5);
            ps.setString(9, a.getEstablecimiento().getCodigo());
            ps.setString(10, a.getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar la actividad. Actualice el listado e intente nuevamente.");
            }
        }
    }

    // Elimina la actividad por su código.
    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM actividad WHERE codigo = ?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo eliminar la actividad. Actualice el listado e intente nuevamente.");
            }
        }
    }

    
    // Deja en NULL los campos que no corresponden al tipo de actividad.
    private void llenarDatosPropios(PreparedStatement ps, ActividadAmbiental a, int desde) throws SQLException {
        if (a instanceof VisitaGuiada v) {
            ps.setString(desde, v.getDificultad().name());
            ps.setDouble(desde + 1, v.getLongitudKm());
            ps.setNull(desde + 2, Types.VARCHAR);
            ps.setNull(desde + 3, Types.VARCHAR);
        } else if (a instanceof Taller t) {
            ps.setNull(desde, Types.VARCHAR);
            ps.setNull(desde + 1, Types.NUMERIC);
            ps.setString(desde + 2, t.getTema().name());
            ps.setString(desde + 3, t.getKit().name());
        }
    }

    
    // Convierte la fila en una visita guiada o un taller según el tipo.
    private ActividadAmbiental convertir(ResultSet rs) throws SQLException {
        Establecimiento est = new Establecimiento(rs.getString("est_codigo"), rs.getString("est_nombre"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        java.time.LocalDate fecha = rs.getDate("fecha_registro").toLocalDate();
        int participantes = rs.getInt("participantes");
        int duracion = rs.getInt("duracion_horas");
        Estado estado = Estado.valueOf(rs.getString("estado"));

        TipoActividad tipo = TipoActividad.valueOf(rs.getString("tipo"));
        if (tipo == TipoActividad.VISITA_GUIADA) {
            return new VisitaGuiada(codigo, descripcion, fecha, participantes, duracion, estado, est,
                    Dificultad.valueOf(rs.getString("dificultad")), rs.getDouble("longitud_km"));
        }
        return new Taller(codigo, descripcion, fecha, participantes, duracion, estado, est,
                Tema.valueOf(rs.getString("tema")), Kit.valueOf(rs.getString("kit")));
    }
}
