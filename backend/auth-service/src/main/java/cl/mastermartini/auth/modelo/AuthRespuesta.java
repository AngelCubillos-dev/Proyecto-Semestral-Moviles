package cl.mastermartini.auth.modelo;

/** e registro y login*/
public record AuthRespuesta(String token, String tipo, long expiraEnSegundos, UsuarioRespuesta usuario) { }
