package co.edu.humboldt.plataformacasos.sesiones.servicio.repeticion;

import co.edu.humboldt.plataformacasos.compartido.excepcion.ReglaNegocioException;
import co.edu.humboldt.plataformacasos.sesiones.dominio.SolicitudRepeticion;
// Patrón Chain of Responsibility: eslabón de repetición que exige que ningún intento siga en curso.
/**
 #REQUISITO RF-25
 Para qué sirve: la segunda oportunidad solo se concede cuando la primera ya terminó. Mientras el
 estudiante tenga un intento EN_CURSO se rechaza; un intento FINALIZADA o INCOMPLETA cuenta como terminado.
 */
public class ValidadorIntentoEnCurso extends ValidadorRepeticion {
    @Override
    protected void comprobar(SolicitudRepeticion s) {
        if (s.datos().intentoEnCurso()) {
            throw new ReglaNegocioException("El estudiante tiene un intento en curso: espera a que lo finalice para autorizar otro");
        }
    }
}
