package org.example.repository;

import org.example.config.DatabaseConfig;
import org.example.model.Reporte;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteRepository {

    public List<Reporte> findAll() throws SQLException {
        return findAll(false);
    }

    public List<Reporte> findAll(boolean soloActivos) throws SQLException {
        List<Reporte> reportes = new ArrayList<>();
        String query = "SELECT id_reporte, id_usuario, id_tipo, id_ubicacion, referencia, descripcion, id_estado, fecha_creacion, fecha_actualizacion, activo FROM reporte";

        if (soloActivos) {
            query += " WHERE activo = 1";
        }

        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query);
                ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                Reporte reporte = new Reporte();
                reporte.setId_reporte(rs.getInt("id_reporte"));
                reporte.setId_usuario(rs.getInt("id_usuario"));
                reporte.setid_tipo(rs.getInt("id_tipo"));
                reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                reporte.setReferencia(rs.getString("referencia"));
                reporte.setDescripcion(rs.getString("descripcion"));
                reporte.setId_estado(rs.getInt("id_estado"));
                reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                reporte.setActivo(rs.getBoolean("activo"));
                reportes.add(reporte);
            }
        }
        return reportes;
    }

    public Reporte findById(int id_reporte) throws SQLException {
        Reporte reporte = null;
        String query = "SELECT id_reporte, id_usuario, id_tipo, id_ubicacion, referencia, descripcion, id_estado, fecha_creacion, fecha_actualizacion, activo FROM reporte WHERE id_reporte = ? AND activo = 1";

        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query);
        ) {
            ps.setInt(1, id_reporte);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    reporte = new Reporte();
                    reporte.setId_reporte(rs.getInt("id_reporte"));
                    reporte.setId_usuario(rs.getInt("id_usuario"));
                    reporte.setid_tipo(rs.getInt("id_tipo"));
                    reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                    reporte.setReferencia(rs.getString("referencia"));
                    reporte.setDescripcion(rs.getString("descripcion"));
                    reporte.setId_estado(rs.getInt("id_estado"));
                    reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                    reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                    reporte.setActivo(rs.getBoolean("activo"));
                }
            }
        }
        return reporte;
    }

    public int save(Reporte reporte) {
        String query = "INSERT INTO reporte (id_usuario, id_tipo, id_ubicacion, referencia, descripcion) VALUES (?, ?, ?, ?, ?)";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setInt(1, reporte.getId_usuario());
            ps.setInt(2, reporte.getid_tipo());
            ps.setInt(3, reporte.getId_ubicacion());
            ps.setString(4, reporte.getReferencia());
            ps.setString(5, reporte.getDescripcion());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando reporte: " + e.getMessage(), e);
        }
        return -1;
    }

    public boolean update(int id_reporte, Reporte reporte) {
        String query = "UPDATE reporte SET id_usuario = ?, id_tipo = ?, id_ubicacion = ?, referencia = ?, descripcion = ?, id_estado = ?, activo = ? WHERE id_reporte = ?";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {

            ps.setInt(1, reporte.getId_usuario());
            ps.setInt(2, reporte.getid_tipo());
            ps.setInt(3, reporte.getId_ubicacion());
            ps.setString(4, reporte.getReferencia());
            ps.setString(5, reporte.getDescripcion());
            ps.setInt(6, reporte.getId_estado());
            ps.setBoolean(7, reporte.isActivo());
            ps.setInt(8, id_reporte);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando reporte con ID " + id_reporte + ": " + e.getMessage(), e);
        }
    }

    public int getTotalReportes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reporte WHERE activo = 1";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int getTotalReportesResueltos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reporte WHERE id_estado = 2 AND activo = 1";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public double getTiempoPromedioResolucionHoras() throws SQLException {
        String sql = """
                    SELECT AVG(TIMESTAMPDIFF(HOUR, fecha_creacion, fecha_actualizacion)) AS promedio_horas
                    FROM reporte
                    WHERE id_estado = 2 AND fecha_actualizacion IS NOT NULL AND activo = 1
                """;
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            rs.next();
            return rs.getDouble("promedio_horas");
        }
    }

    public List<Reporte> findBySeccionPaginado(int idSeccion, int page, int size) throws SQLException {
        List<Reporte> reportes = new ArrayList<>();
        int offset = (page - 1) * size;

        String query = """
        SELECT r.id_reporte, r.id_usuario, r.id_tipo, r.id_ubicacion, r.referencia,
               r.descripcion, r.id_estado, r.fecha_creacion, r.fecha_actualizacion, r.activo
        FROM reporte r
        JOIN ubicacioncalleseccion ucs ON r.id_ubicacion = ucs.id_ubicacion
        WHERE ucs.id_seccion = ? AND r.activo = 1
        ORDER BY r.fecha_creacion DESC
        LIMIT ? OFFSET ?
    """;

        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {
            ps.setInt(1, idSeccion);
            ps.setInt(2, size);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId_reporte(rs.getInt("id_reporte"));
                    reporte.setId_usuario(rs.getInt("id_usuario"));
                    reporte.setid_tipo(rs.getInt("id_tipo"));
                    reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                    reporte.setReferencia(rs.getString("referencia"));
                    reporte.setDescripcion(rs.getString("descripcion"));
                    reporte.setId_estado(rs.getInt("id_estado"));
                    reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                    reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                    reporte.setActivo(rs.getBoolean("activo"));
                    reportes.add(reporte);
                }
            }
        }

        return reportes;
    }


    public List<Reporte> findByTipoPaginado(int idTipo, int page, int size) throws SQLException {
        List<Reporte> reportes = new ArrayList<>();
        int offset = (page - 1) * size;

        String query = "SELECT id_reporte, id_usuario, id_tipo, id_ubicacion, referencia, descripcion, id_estado, fecha_creacion, fecha_actualizacion, activo " +
                "FROM reporte " +
                "WHERE id_tipo = ? AND activo = 1 " +
                "ORDER BY fecha_creacion DESC " +
                "LIMIT ? OFFSET ?";

        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {
            ps.setInt(1, idTipo);
            ps.setInt(2, size);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId_reporte(rs.getInt("id_reporte"));
                    reporte.setId_usuario(rs.getInt("id_usuario"));
                    reporte.setid_tipo(rs.getInt("id_tipo"));
                    reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                    reporte.setReferencia(rs.getString("referencia"));
                    reporte.setDescripcion(rs.getString("descripcion"));
                    reporte.setId_estado(rs.getInt("id_estado"));
                    reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                    reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                    reporte.setActivo(rs.getBoolean("activo"));
                    reportes.add(reporte);
                }
            }
        }

        return reportes;
    }


    public List<Reporte> findByEstadoPaginado(int idEstado, int page, int size) throws SQLException {
        List<Reporte> reportes = new ArrayList<>();
        int offset = (page - 1) * size;

        String query = """
        SELECT id_reporte, id_usuario, id_tipo, id_ubicacion, referencia, descripcion,
               id_estado, fecha_creacion, fecha_actualizacion, activo
        FROM reporte
        WHERE id_estado = ? AND activo = 1
        ORDER BY fecha_creacion DESC
        LIMIT ? OFFSET ?
    """;

        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {
            ps.setInt(1, idEstado);
            ps.setInt(2, size);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId_reporte(rs.getInt("id_reporte"));
                    reporte.setId_usuario(rs.getInt("id_usuario"));
                    reporte.setid_tipo(rs.getInt("id_tipo"));
                    reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                    reporte.setReferencia(rs.getString("referencia"));
                    reporte.setDescripcion(rs.getString("descripcion"));
                    reporte.setId_estado(rs.getInt("id_estado"));
                    reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                    reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                    reporte.setActivo(rs.getBoolean("activo"));
                    reportes.add(reporte);
                }
            }
        }

        return reportes;
    }


    public List<Reporte> findByUsuario(int idUsuario) throws SQLException {
        List<Reporte> reportes = new ArrayList<>();
        String query = "SELECT id_reporte, id_usuario, id_tipo, id_ubicacion, referencia, descripcion, id_estado, fecha_creacion, fecha_actualizacion, activo FROM reporte WHERE id_usuario = ? AND activo = 1";

        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId_reporte(rs.getInt("id_reporte"));
                    reporte.setId_usuario(rs.getInt("id_usuario"));
                    reporte.setid_tipo(rs.getInt("id_tipo"));
                    reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                    reporte.setReferencia(rs.getString("referencia"));
                    reporte.setDescripcion(rs.getString("descripcion"));
                    reporte.setId_estado(rs.getInt("id_estado"));
                    reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                    reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                    reporte.setActivo(rs.getBoolean("activo"));
                    reportes.add(reporte);
                }
            }
        }
        return reportes;
    }

    public List<Reporte> findAllWithPagination(int limit, int offset) throws SQLException {
        List<Reporte> reportes = new ArrayList<>();
        String sql = "SELECT * FROM reporte WHERE activo = 1 ORDER BY fecha_creacion DESC, id_reporte DESC LIMIT ? OFFSET ?";

        try (Connection c = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            stmt.setInt(2, offset);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId_reporte(rs.getInt("id_reporte"));
                    reporte.setId_usuario(rs.getInt("id_usuario"));
                    reporte.setid_tipo(rs.getInt("id_tipo"));
                    reporte.setId_ubicacion(rs.getInt("id_ubicacion"));
                    reporte.setReferencia(rs.getString("referencia"));
                    reporte.setDescripcion(rs.getString("descripcion"));
                    reporte.setId_estado(rs.getInt("id_estado"));
                    reporte.setFecha_creacion(rs.getTimestamp("fecha_creacion"));
                    reporte.setFecha_actualizacion(rs.getTimestamp("fecha_actualizacion"));
                    reporte.setActivo(rs.getBoolean("activo"));
                    reportes.add(reporte);
                }
            }
        }

        return reportes;

    }

    public List<Map<String, Object>> obtenerCantidadReportesPorTipo() throws SQLException {
        String query = """
                    SELECT 
                        tr.nombre_tipo AS tipo,
                        COUNT(r.id_reporte) AS cantidad
                    FROM 
                        reporte r
                    JOIN 
                        tiporeporte tr ON r.id_tipo = tr.id_tipo
                    
                    GROUP BY 
                        tr.nombre_tipo
                    ORDER BY 
                        cantidad DESC
   
                """;

        List<Map<String, Object>> resultados = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getDataSource().getConnection();

             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("tipo", rs.getString("tipo"));
                fila.put("cantidad", rs.getInt("cantidad"));
                resultados.add(fila);
            }
        }

        return resultados;
    }

    public org.example.DTO.EstadisticasResumenDTO obtenerEstadisticasResumen() throws SQLException {
        int total = getTotalReportes();
        int resueltos = getTotalReportesResueltos();
        double promedioHoras = getTiempoPromedioResolucionHoras();
        int TotalReportesGeneral = getTotalReportesGeneral();

        Map<String, Integer> porTipo = new HashMap<>();
        for (Map<String, Object> fila : obtenerCantidadReportesPorTipo()) {
            porTipo.put((String) fila.get("tipo"), (Integer) fila.get("cantidad"));
        }

        Map<String, Integer> porSeccion = obtenerCantidadReportesPorSeccion();


        return new org.example.DTO.EstadisticasResumenDTO(total, resueltos, promedioHoras, TotalReportesGeneral, porTipo, porSeccion);
    }

    public Map<String, Integer> obtenerCantidadReportesPorSeccion() throws SQLException {
        String query = """
                    SELECT s.nombre_seccion AS seccion, COUNT(r.id_reporte) AS cantidad
                    FROM reporte r
                    JOIN ubicacioncalleseccion ucs ON r.id_ubicacion = ucs.id_ubicacion
                    JOIN seccion s ON ucs.id_seccion = s.id_seccion
                    
                    GROUP BY s.nombre_seccion
                    ORDER BY cantidad DESC
                """;

        Map<String, Integer> resultados = new HashMap<>();

        try (Connection c = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.put(rs.getString("seccion"), rs.getInt("cantidad"));
            }
        }

        return resultados;
    }

    /**
     * Actualiza el estado de un reporte dado su id.
     * Usado para cambiar el estado a resuelto (id_estado = 2).
     */
    public boolean actualizarEstado(int id_reporte, int nuevoEstadoId) throws SQLException {
        String query = "UPDATE reporte SET id_estado = ?, fecha_actualizacion = CURRENT_TIMESTAMP WHERE id_reporte = ?";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {
            ps.setInt(1, nuevoEstadoId);
            ps.setInt(2, id_reporte);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateActivoStatus(int id_reporte, boolean nuevoEstadoActivo) {
        String query = "UPDATE reporte SET activo = ? WHERE id_reporte = ?";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(query)
        ) {
            ps.setBoolean(1, nuevoEstadoActivo);
            ps.setInt(2, id_reporte);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando estado activo del reporte con ID " + id_reporte + ": " + e.getMessage(), e);
        }
    }

    public int getTotalReportesGeneral() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reporte";
        try (
                Connection c = DatabaseConfig.getDataSource().getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int getTotalByEstado(int idEstado) throws SQLException {
        String query = "SELECT COUNT(*) FROM reporte WHERE activo = 1 AND id_estado = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idEstado);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int getTotalBySeccion(int idSeccion) throws SQLException {
        String query = """
        SELECT COUNT(*) FROM reporte r
        JOIN ubicacioncalleseccion ucs ON r.id_ubicacion = ucs.id_ubicacion
        WHERE r.activo = 1 AND ucs.id_seccion = ?
    """;
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idSeccion);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int getTotalByTipo(int idTipo) throws SQLException {
        String query = "SELECT COUNT(*) FROM reporte WHERE activo = 1 AND id_tipo = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idTipo);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }


}