package org.example.DTO;

import java.util.Map;

public class EstadisticasResumenDTO {
    private int totalReportes;
    private int reportesResueltos;
    private double promedioHorasResolucion;
    private int TotalReportesGeneral;
    private Map<String, Integer> reportesPorTipo;
    private Map<String, Integer> reportesPorSeccion;

    public  EstadisticasResumenDTO(int totalReportes, int reportesResueltos, double promedioHorasResolucion,int TotalReportesGeneral,
                                   Map<String, Integer> reportesPorTipo, Map<String, Integer> reportesPorSeccion) {
        this.totalReportes = totalReportes;
        this.reportesResueltos = reportesResueltos;
        this.promedioHorasResolucion = promedioHorasResolucion;
        this.TotalReportesGeneral = TotalReportesGeneral;
        this.reportesPorTipo = reportesPorTipo;
        this.reportesPorSeccion = reportesPorSeccion;
    }

    // Getters y setters (o usa lombok para simplificar)
    public int getTotalReportes() { return totalReportes; }
    public int getReportesResueltos() { return reportesResueltos; }
    public double getPromedioHorasResolucion() { return promedioHorasResolucion; }
    public int getTotalReportesGeneral(){return TotalReportesGeneral;}
    public Map<String, Integer> getReportesPorTipo() { return reportesPorTipo; }
    public Map<String, Integer> getReportesPorSeccion() { return reportesPorSeccion; }

    public void setTotalReportes(int totalReportes) { this.totalReportes = totalReportes; }
    public void setReportesResueltos(int reportesResueltos) { this.reportesResueltos = reportesResueltos; }
    public void setPromedioHorasResolucion(double promedioHorasResolucion) { this.promedioHorasResolucion = promedioHorasResolucion; }
    public void setTotalReportesGeneral(int TotalReportesGeneral) {this.TotalReportesGeneral=TotalReportesGeneral;}
    public void setReportesPorTipo(Map<String, Integer> reportesPorTipo) { this.reportesPorTipo = reportesPorTipo; }
    public void setReportesPorSeccion(Map<String, Integer> reportesPorSeccion) { this.reportesPorSeccion = reportesPorSeccion; }
}
