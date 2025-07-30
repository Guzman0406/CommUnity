package org.example.service;

import org.example.config.DatabaseConfig;
import org.example.model.Reporte;
import org.example.repository.ReporteRepository;

import java.sql.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReporteService {

    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    /**
     * Obtiene todos los reportes (activos o no)
     */
    public List<Reporte> findAll() throws SQLException {
        return reporteRepository.findAll();
    }

    /**
     * Busca un reporte por su ID
     */
    public Reporte findById(int id_reporte) throws SQLException {
        return reporteRepository.findById(id_reporte);
    }

    /**
     * Guarda un nuevo reporte, asignando fechas y activo = 1 por defecto
     */
    public int save(Reporte reporte) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        reporte.setFecha_creacion(now);
        reporte.setFecha_actualizacion(now);
        reporte.setActivo(true);
        return reporteRepository.save(reporte);
    }

    /**
     * Actualiza un reporte existente por ID, actualizando también la fecha de actualización
     */
    public boolean update(int id_reporte, Reporte reporte) {
        reporte.setFecha_actualizacion(new Timestamp(System.currentTimeMillis()));
        return reporteRepository.update(id_reporte, reporte);
    }

    /**
     * Cambia el estado de un reporte únicamente a 2 (resuelto).
     * Retorna false si se intenta cambiar a otro estado.
     */
    public boolean cambiarEstado(int idReporte, int nuevoEstadoId) throws SQLException {
        if (nuevoEstadoId != 2) {
            return false; // Solo se permite cambiar a estado 2 (resuelto)
        }
        return reporteRepository.actualizarEstado(idReporte, nuevoEstadoId);
    }

    /**
     * Elimina lógicamente un reporte (lo desactiva poniendo activo = false)
     */
    public boolean eliminarLogicamente(int id_reporte) {
        return reporteRepository.updateActivoStatus(id_reporte, false);
    }

    /**
     * Obtiene solo los reportes activos
     */
    public List<Reporte> findActiveReports() throws SQLException {
        return reporteRepository.findAll(true);
    }

    /**
     * Cuenta el total de reportes en la base de datos
     */
    public int getTotalReportes() throws SQLException {
        return reporteRepository.getTotalReportes();
    }

    /**
     * Cuenta el total de reportes que están resueltos (estado = 2)
     */
    public int getTotalReportesResueltos() throws SQLException {
        return reporteRepository.getTotalReportesResueltos();
    }

    /**
     * Calcula el tiempo promedio de resolución de los reportes resueltos (en horas)
     */
    public double getTiempoPromedioResolucionHoras() throws SQLException {
        return reporteRepository.getTiempoPromedioResolucionHoras();
    }

    /**
     * Busca reportes filtrando por sección
     */
    public List<Reporte> findBySeccionPaginado(int idSeccion, int page, int size) throws SQLException {
        return reporteRepository.findBySeccionPaginado(idSeccion, page, size);
    }


    /**
     * Busca reportes filtrando por tipo de incidente
     */
    public List<Reporte> findByTipoPaginado(int idTipo, int page, int size) throws SQLException {
        return reporteRepository.findByTipoPaginado(idTipo, page, size);
    }


    /**
     * Busca reportes filtrando por estado (pendiente, resuelto, etc.)
     */
    public List<Reporte> findByEstadoPaginado(int idEstado, int page, int size) throws SQLException {
        return reporteRepository.findByEstadoPaginado(idEstado, page, size);
    }


    /**
     * Busca reportes filtrando por usuario que los creó
     */
    public List<Reporte> findByUsuario(int idUsuario) throws SQLException {
        return reporteRepository.findByUsuario(idUsuario);
    }

    /**
     * Obtiene reportes con paginación (limite y página)
     */
    public List<Reporte> getAllReportesPaginados(int page, int limit) throws SQLException {
        int offset = (page - 1) * limit;
        return reporteRepository.findAllWithPagination(limit, offset);
    }

    /**
     * Obtiene la cantidad de reportes agrupados por tipo de incidente
     */
    public List<Map<String, Object>> obtenerCantidadReportesPorTipo() throws SQLException {
        return reporteRepository.obtenerCantidadReportesPorTipo();
    }

    /**
     * Obtiene estadísticas resumidas: total, resueltos, promedio horas, reportes por tipo y por sección
     */
    public org.example.DTO.EstadisticasResumenDTO obtenerEstadisticasResumen() throws SQLException {
        int totalReportes = reporteRepository.getTotalReportes();
        int reportesResueltos = reporteRepository.getTotalReportesResueltos();
        double promedioHorasResolucion = reporteRepository.getTiempoPromedioResolucionHoras();
        int TotalReportesGeneral = reporteRepository.getTotalReportesGeneral();

        List<Map<String, Object>> listaPorTipo = reporteRepository.obtenerCantidadReportesPorTipo();
        Map<String, Integer> reportesPorTipo = listaPorTipo.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("tipo"),
                        m -> ((Number) m.get("cantidad")).intValue()
                ));

        Map<String, Integer> reportesPorSeccion = reporteRepository.obtenerCantidadReportesPorSeccion();

        return new org.example.DTO.EstadisticasResumenDTO(
                totalReportes,
                reportesResueltos,
                promedioHorasResolucion,
                TotalReportesGeneral,
                reportesPorTipo,
                reportesPorSeccion
        );
    }

    public int getTotalReportesGeneral() throws SQLException {
        return reporteRepository.getTotalReportesGeneral();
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
