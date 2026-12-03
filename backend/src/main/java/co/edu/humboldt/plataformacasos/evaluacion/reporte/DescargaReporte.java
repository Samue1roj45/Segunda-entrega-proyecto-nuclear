package co.edu.humboldt.plataformacasos.evaluacion.reporte;

/**
 * Sujeto del Proxy de descarga de reportes (RF-16). El reporte puede pedirse por caso, por sesión o por estudiante.
 */
public interface DescargaReporte {

    ArchivoReporte pdf(Long practicaId, Long estudianteId, Long casoId);

    ArchivoReporte excel(Long practicaId, Long estudianteId, Long casoId);

    default ArchivoReporte pdf(Long practicaId, Long estudianteId) {
        return pdf(practicaId, estudianteId, null);
    }

    default ArchivoReporte excel(Long practicaId, Long estudianteId) {
        return excel(practicaId, estudianteId, null);
    }
}
