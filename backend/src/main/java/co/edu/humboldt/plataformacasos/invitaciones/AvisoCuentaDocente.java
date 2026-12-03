package co.edu.humboldt.plataformacasos.invitaciones;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/** Correo que recibe un docente cuando el administrador le crea la cuenta: le avisa y lo lleva a iniciar sesión. */
@Component
public class AvisoCuentaDocente {

    private static final Logger LOG = LoggerFactory.getLogger(AvisoCuentaDocente.class);

    private final JavaMailSender correo;
    private final PropiedadesInvitaciones propiedades;
    private final String remitente;

    public AvisoCuentaDocente(JavaMailSender correo, PropiedadesInvitaciones propiedades,
                              @Value("${app.mail.from:no-reply@institucion.edu.co}") String remitente) {
        this.correo = correo;
        this.propiedades = propiedades;
        this.remitente = remitente;
    }

    /** Devuelve true si el correo salió; un fallo de envío no deshace la creación de la cuenta. */
    public boolean avisar(String para, String nombre) {
        String enlace = propiedades.urlFrontend().replaceAll("/+$", "") + "/login";
        String titulo = "Ya eres docente en SOMA";
        List<String> parrafos = List.of(
                "Hola " + nombre + ", el administrador de la plataforma te registró como docente en SOMA.",
                "Ingresa con tu correo " + para + " y la contraseña que te entregó el administrador.");
        String nota = "Si no esperabas este correo, comunícate con el administrador de la plataforma.";
        try {
            var m = correo.createMimeMessage();
            var h = new MimeMessageHelper(m, true, "UTF-8");
            h.setFrom(remitente);
            h.setTo(para);
            h.setSubject("SOMA · Te registraron como docente");
            h.setText(titulo + "\n\n" + String.join("\n\n", parrafos) + "\n\nIniciar sesión: " + enlace + "\n\n" + nota + "\n\n— Plataforma SOMA",
                    PlantillaCorreo.html(titulo, parrafos, "Iniciar sesión", enlace, nota));
            correo.send(m);
            return true;
        } catch (Exception e) {
            LOG.warn("No se pudo enviar el aviso de cuenta docente a {}: {}", para, e.getMessage());
            return false;
        }
    }
}
