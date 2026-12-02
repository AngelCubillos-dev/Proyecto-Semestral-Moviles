package cl.mastermartini.auth.error;

/** Error responde 400 con "errores" */
public class ValidacionNegocioException extends RuntimeException {
    private final String campo;

    public ValidacionNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
