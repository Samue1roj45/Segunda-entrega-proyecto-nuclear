package co.edu.humboldt.plataformacasos.evaluacion.reporte;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Textos legibles para los reportes (PDF y Excel): el dato crudo sigue siendo el mismo, solo cambia cómo se lee. */
final class EtiquetasReporte {

    static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.of("es", "CO"));

    private EtiquetasReporte() {
    }

    /** FINALIZADA → «Finalizada», NO_INICIADA → «No iniciada». */
    static String estado(String crudo) {
        if (crudo == null || crudo.isBlank()) {
            return "-";
        }
        String t = crudo.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    static String nota(BigDecimal nota) {
        return nota == null ? "-" : nota.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    static String fecha(OffsetDateTime fecha) {
        return fecha == null ? "" : fecha.format(FECHA_HORA);
    }

    /** Promedio de la nota oficial por estudiante (una nota por estudiante), o null si nadie tiene nota oficial. */
    static BigDecimal promedioOficial(List<FilaReporteEvaluacion> filas) {
        var porEstudiante = new java.util.LinkedHashMap<String, BigDecimal>();
        for (FilaReporteEvaluacion f : filas) {
            if (f.notaOficial() != null) {
                porEstudiante.put(f.practicaId() + ":" + f.estudianteId(), f.notaOficial());
            }
        }
        if (porEstudiante.isEmpty()) {
            return null;
        }
        BigDecimal suma = porEstudiante.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return suma.divide(BigDecimal.valueOf(porEstudiante.size()), 2, RoundingMode.HALF_UP);
    }

    static long estudiantes(List<FilaReporteEvaluacion> filas) {
        return filas.stream().map(f -> f.practicaId() + ":" + f.estudianteId()).distinct().count();
    }

    static long contar(List<FilaReporteEvaluacion> filas, String clasificacion) {
        return filas.stream().filter(f -> clasificacion.equals(f.clasificacion())).count();
    }
}
