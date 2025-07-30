package org.example.routes;

import io.javalin.Javalin;
import org.example.di.AppModule;
import org.example.controller.ReporteController; // Asegúrate de que esta importación exista

public class ReporteRoutes {

    public static void registerRoutes(Javalin app) {
        ReporteController reporteController = AppModule.getReporteController();

        // Estadísticas resumen (para PDF, reportes, etc)
        app.get("/reportes/estadisticas/resumen", reporteController::obtenerEstadisticasResumen);

        //estos son para el total de reportes con filtros
        //los 3 es para eso
        app.get("/reportes/total/estado/{idEstado}", reporteController::getTotalByEstado);
        app.get("/reportes/total/seccion/{idSeccion}", reporteController::getTotalBySeccion);
        app.get("/reportes/total/tipo/{idTipo}", reporteController::getTotalByTipo);



        // Total de reportes
        app.get("/reportes/total", reporteController::getTotalReportes);

        //Total de reportes en general (sin importar si son activos o no)
        app.get("/reportes/total-general", reporteController::getTotalReportesGeneral);

        // Reportes paginados (9 por página), ejemplo: /reportes?page=1
        app.get("/reportes", reporteController::getReportesPaginados);

        // Total de reportes resueltos
        app.get("/reportes/resueltos/total", reporteController::getTotalReportesResueltos);

        // Tiempo promedio en resolver reportes (horas)
        app.get("/reportes/tiempo-promedio", reporteController::getTiempoPromedioResolucion);

        // Filtrar reportes por sección + paginacion, ejemplo: /reportes/seccion/3
        app.get("/reportes/seccion-paginado", reporteController::findBySeccionPaginado);


        // Filtrar reportes por tipo, ejemplo: /reportes/tipo?id_tipo=2
        app.get("/reportes/tipo-paginado", reporteController::findByTipoPaginado);


        // Crear un nuevo reporte, datos desde usuario hasta descripción
        app.post("/reportes", reporteController::createReporte);

        // Actualizar un reporte específico (por id)
        app.put("/reportes/{id}", reporteController::updateReporte);

        // Cambiar estado de reporte a resuelto, ejemplo: /reportes/{id}/resolver
        app.post("/reportes/{id}/resolver", reporteController::resolverReporte);

        // Obtener reportes por estado paginados, ejemplo: /reportes/estado?id_estado=1
        app.get("/reportes/estado-paginado", reporteController::findByEstadoPaginado);

        // Obtener reportes por usuario, ejemplo: /reportes/usuario?id_usuario=5
        app.get("/reportes/usuario", reporteController::findByUsuario);

        // Estadísticas: cantidad de reportes por tipo de incidente
        app.get("/estadisticas/por-tipo", reporteController::obtenerCantidadPorTipo);

        // Eliminación lógica de reporte (marca activo=false)
        app.delete("/reportes/{id}", reporteController::eliminarLogicamenteReporte);

        // Obtener reporte por id - debe ir al final para no interferir con otras rutas
        app.get("/reportes/{id}", reporteController::getReporteById);
    }
}
