package cl.mastermartini.auth.modelo;

/** Datos públicos del usuario (nunca incluye la contraseña ni su hash). */
public record UsuarioRespuesta(Long id, String nombre, String email, String telefono, String rol) {

    public static UsuarioRespuesta de(Usuario u) {
        return new UsuarioRespuesta(u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(), u.getRol());
    }
}
