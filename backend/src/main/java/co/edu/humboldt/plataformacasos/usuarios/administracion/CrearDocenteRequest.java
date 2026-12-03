package co.edu.humboldt.plataformacasos.usuarios.administracion;

/** Cuerpo de POST /api/admin/docentes. La contraseña la define el administrador y se guarda solo como hash. */
public record CrearDocenteRequest(String nombreCompleto, String correoInstitucional, String contrasena) {

    public CrearDocenteRequest(String nombreCompleto, String correoInstitucional) {
        this(nombreCompleto, correoInstitucional, null);
    }
}
