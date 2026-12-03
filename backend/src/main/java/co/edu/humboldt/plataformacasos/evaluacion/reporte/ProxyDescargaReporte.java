package co.edu.humboldt.plataformacasos.evaluacion.reporte;

import co.edu.humboldt.plataformacasos.usuarios.dominio.Permiso;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.humboldt.plataformacasos.evaluacion.contrato.ActorActual;
import co.edu.humboldt.plataformacasos.compartido.excepcion.AccesoDenegadoException;
import co.edu.humboldt.plataformacasos.evaluacion.participacion.AccesoEvaluacion;

// Patrón Proxy de protección: sólo el docente con permiso puede descargar reportes.
/**
 * Protection Proxy RF-16: el estudiante no descarga ajenos; el docente no descarga otra práctica.
 * No recalcula ni cambia notas de intento.
 */
@Service
public class ProxyDescargaReporte implements DescargaReporte {

    private final FachadaReportes real;
    private final AccesoEvaluacion acceso;

    public ProxyDescargaReporte(FachadaReportes real, AccesoEvaluacion acceso) {
        this.real = real;
        this.acceso = acceso;
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivoReporte pdf(Long practicaId, Long estudianteId, Long casoId) {
        return real.pdfDe(filasAutorizadas(practicaId, estudianteId, casoId), casoId);
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivoReporte excel(Long practicaId, Long estudianteId, Long casoId) {
        return real.excelDe(filasAutorizadas(practicaId, estudianteId, casoId), casoId);
    }

    private List<FilaReporteEvaluacion> filasAutorizadas(Long practicaId, Long estudianteId, Long casoId) {
        ActorActual actor = acceso.exigirActor();
        acceso.exigirPermisoDeConsulta(actor, Permiso.DESCARGAR_REPORTES);
        Long estudianteFiltro = estudianteId;
        if (actor.esEstudiante()) {
            if (estudianteId != null && !Objects.equals(estudianteId, actor.estudianteId())) {
                throw new AccesoDenegadoException("Un estudiante solo puede descargar su propio reporte.");
            }
            estudianteFiltro = actor.estudianteId();
        }
        if (practicaId != null && (actor.esDocente() || actor.esAdmin())) {
            acceso.exigirPracticaDocente(practicaId, actor);
        }
        return real.filas(practicaId, estudianteFiltro, casoId).stream()
                .filter(fila -> acceso.visible(actor, fila.practicaId(), fila.estudianteId()))
                .toList();
    }
}
